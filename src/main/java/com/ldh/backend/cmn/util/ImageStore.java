package com.ldh.backend.cmn.util;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.ldh.backend.cmn.exception.BadRequestException;

/**
 * 올린 그림 파일 저장소. app.upload.root 아래 기능별 폴더(profile/, banner/, inquiry/)에 둔다.
 *
 * <p>업로드는 사용자가 서버에 파일을 남기는 일이라 다음을 지킨다.</p>
 * <ul>
 *   <li><b>보내온 파일명과 Content-Type 을 믿지 않는다.</b> 둘 다 마음대로 지어낼 수 있다.
 *       실제 바이트 앞부분(시그니처)을 보고 형식을 판정하고, 저장할 이름은 서버가 짓는다.
 *       덕분에 {@code ../../} 같은 경로 조작이 아예 성립하지 않는다.</li>
 *   <li><b>그림 형식만 받는다.</b> SVG 는 일부러 뺐다. SVG 안에는 스크립트를 넣을 수 있어서
 *       같은 출처로 내려주면 XSS 가 된다.</li>
 *   <li>내려줄 때는 판정한 Content-Type 을 직접 달고 {@code X-Content-Type-Options: nosniff}
 *       를 붙인다 (컨트롤러). 브라우저가 내용을 보고 멋대로 HTML 로 해석하지 않게 하려는 것이다.</li>
 *   <li>최종 경로가 업로드 루트 안인지는 {@link UploadStorage} 가 한 번 더 확인한다.</li>
 * </ul>
 */
@Component
public class ImageStore {

    private static final Logger log = LoggerFactory.getLogger(ImageStore.class);

    /** 2MB. 첨부 문서(10MB)와 달리 화면에 바로 띄우는 그림이라 작게 둔다. */
    private static final long MAX_BYTES = 2L * 1024 * 1024;

    private final UploadStorage storage;

    public ImageStore(UploadStorage storage) {
        this.storage = storage;
    }

    /** 저장한 그림 한 장. */
    public record StoredImage(byte[] bytes, String contentType) {
    }

    /** 받을 수 있는 그림 형식. 확장자와 Content-Type 을 여기서 정한다. */
    private enum ImageType {
        JPEG("jpg", "image/jpeg"),
        PNG("png", "image/png"),
        GIF("gif", "image/gif"),
        WEBP("webp", "image/webp");

        private final String extension;
        private final String contentType;

        ImageType(String extension, String contentType) {
            this.extension = extension;
            this.contentType = contentType;
        }
    }

    /**
     * 그림을 저장하고 업로드 루트 기준 상대경로를 돌려준다.
     *
     * @param subDir     둘 하위 폴더. 코드에 적은 값만 넘긴다. 사용자가 보낸 값을 넘기지 않는다.
     * @param namePrefix 파일명 앞에 붙일 값. 나중에 찾기 쉽게 하려는 것이다. 역시 서버가 정한 값만 넘긴다.
     * @param file       올라온 파일
     */
    public String save(String subDir, String namePrefix, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("이미지 파일이 없습니다.");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new BadRequestException("이미지는 2MB 까지 올릴 수 있습니다.");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new BadRequestException("이미지를 읽지 못했습니다.");
        }

        // 보내온 Content-Type 이 아니라 실제 내용으로 판정한다.
        ImageType type = detectType(bytes);
        if (type == null) {
            throw new BadRequestException("JPG, PNG, GIF, WEBP 형식의 그림만 올릴 수 있습니다.");
        }

        // 파일명은 서버가 짓는다. 올린 쪽 파일명은 쓰지 않는다.
        String fileName = namePrefix + "-" + UUID.randomUUID() + "." + type.extension;
        String relativePath = subDir + "/" + fileName;

        storage.write(relativePath, file);
        log.debug("그림 저장. path={}", relativePath);
        return relativePath;
    }

    /** 저장된 그림을 읽는다. 파일이 없으면 null. */
    public StoredImage read(String relativePath) {
        Path target = storage.find(relativePath);
        if (target == null) {
            return null;
        }
        try {
            byte[] bytes = Files.readAllBytes(target);
            ImageType type = detectType(bytes);
            // 저장할 때 걸렀으므로 보통 null 이 아니다. 만약을 대비해 기본값을 둔다.
            return new StoredImage(bytes, type != null ? type.contentType : "application/octet-stream");
        } catch (IOException e) {
            log.error("그림을 읽지 못했다. path={}", target, e);
            throw new UncheckedIOException(e);
        }
    }

    /** 바꿔치기한 뒤 옛 그림을 지운다. 실패해도 본 작업을 막지는 않는다. */
    public void deleteQuietly(String relativePath) {
        storage.deleteQuietly(relativePath);
    }

    /** DB 가 확정됐으면 옛 그림을, 되돌려졌으면 방금 저장한 그림을 지운다. 없는 쪽은 null 로 둔다. */
    public void cleanUpAfterTransaction(String newPath, String oldPath) {
        storage.cleanUpAfterTransaction(newPath, oldPath);
    }

    /** 앞부분이 그 확장자(jpg, png, gif, webp)의 그림인지. */
    static boolean isType(byte[] head, String extension) {
        ImageType type = detectType(head);
        return type != null && type.extension.equals(extension);
    }

    /** 파일 앞부분 시그니처로 그림 형식을 판정한다. 모르는 형식이면 null. */
    private static ImageType detectType(byte[] b) {
        if (b.length >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            return ImageType.JPEG;
        }
        if (b.length >= 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G'
                && (b[4] & 0xFF) == 0x0D && (b[5] & 0xFF) == 0x0A
                && (b[6] & 0xFF) == 0x1A && (b[7] & 0xFF) == 0x0A) {
            return ImageType.PNG;
        }
        if (b.length >= 6 && b[0] == 'G' && b[1] == 'I' && b[2] == 'F' && b[3] == '8'
                && (b[4] == '7' || b[4] == '9') && b[5] == 'a') {
            return ImageType.GIF;
        }
        if (b.length >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') {
            return ImageType.WEBP;
        }
        return null;
    }
}
