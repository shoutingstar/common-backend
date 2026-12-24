package com.ldh.backend.cmn.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.ldh.backend.cmn.exception.BadRequestException;

/**
 * 문서와 그림 첨부파일 저장소. 화면에 바로 띄울 그림 한 장은 ImageStore 를 쓴다.
 *
 * <ul>
 *   <li><b>확장자와 실제 내용이 모두 맞아야 받는다.</b> 이름만 바꾼 실행 파일을 막는다.
 *       HTML 과 SVG 는 스크립트를 넣을 수 있어 받지 않는다.</li>
 *   <li>저장할 이름은 서버가 짓는다. 원래 이름은 보여 주고 내려줄 때만 쓴다.</li>
 *   <li>내려줄 때는 형식과 상관없이 <b>늘 내려받기</b>(attachment)로 준다. 브라우저가 열어 보지 않게 한다.</li>
 * </ul>
 */
@Component
public class AttachFileStore {

    /** 파일 하나의 크기. spring.servlet.multipart.max-file-size 와 맞춘다. */
    private static final long MAX_BYTES = 10L * 1024 * 1024;
    private static final int MAX_NAME_LENGTH = 200;
    /** 형식을 알아보는 데 읽는 앞부분. PDF 는 표시가 조금 뒤에 올 수 있다. */
    private static final int HEAD_BYTES = 1024;

    private static final Predicate<byte[]> ZIP = head -> startsWith(head, 'P', 'K', 3, 4);
    /** 옛 오피스와 한글(HWP 5) 문서. 암호를 건 새 오피스 문서도 이 형식이다. */
    private static final Predicate<byte[]> OLE = head -> startsWith(head, 0xD0, 0xCF, 0x11, 0xE0, 0xA1, 0xB1, 0x1A, 0xE1);
    private static final Predicate<byte[]> PDF =
            head -> new String(head, StandardCharsets.ISO_8859_1).contains("%PDF-");
    private static final Predicate<byte[]> HWP3 = head -> startsWith(head, 'H', 'W', 'P', ' ', 'D', 'o', 'c');

    /** 받을 확장자와, 그 확장자라면 가져야 할 내용. */
    private static final Map<String, Predicate<byte[]>> TYPES = Map.ofEntries(
            Map.entry("pdf", PDF),
            Map.entry("hwp", OLE.or(HWP3)),
            Map.entry("hwpx", ZIP),
            Map.entry("doc", OLE),
            Map.entry("xls", OLE),
            Map.entry("ppt", OLE),
            Map.entry("docx", ZIP.or(OLE)),
            Map.entry("xlsx", ZIP.or(OLE)),
            Map.entry("pptx", ZIP.or(OLE)),
            Map.entry("zip", ZIP),
            Map.entry("jpg", head -> ImageStore.isType(head, "jpg")),
            Map.entry("jpeg", head -> ImageStore.isType(head, "jpg")),
            Map.entry("png", head -> ImageStore.isType(head, "png")),
            Map.entry("gif", head -> ImageStore.isType(head, "gif")),
            Map.entry("webp", head -> ImageStore.isType(head, "webp")));

    private final UploadStorage storage;

    public AttachFileStore(UploadStorage storage) {
        this.storage = storage;
    }

    /** 저장한 첨부파일. fileName 은 보여 줄 이름, path 는 업로드 폴더 기준 경로. */
    public record StoredFile(String fileName, String path, long size) {
    }

    /**
     * 첨부파일을 저장한다. 트랜잭션이 되돌려지면 저장한 파일도 지운다.
     *
     * @param subDir     둘 하위 폴더. 코드에 적은 값만 넘긴다.
     * @param namePrefix 파일명 앞에 붙일 값. 역시 서버가 정한 값만 넘긴다.
     */
    public StoredFile save(String subDir, String namePrefix, MultipartFile file) {
        String fileName = cleanName(file.getOriginalFilename());
        if (file.isEmpty()) {
            throw new BadRequestException("빈 파일은 올릴 수 없습니다: " + fileName);
        }
        if (file.getSize() > MAX_BYTES) {
            throw new BadRequestException("파일 하나는 10MB 까지 올릴 수 있습니다: " + fileName);
        }
        String extension = extensionOf(fileName);
        Predicate<byte[]> type = TYPES.get(extension);
        if (type == null) {
            throw new BadRequestException("올릴 수 없는 형식입니다: " + fileName);
        }
        if (!type.test(readHead(file))) {
            throw new BadRequestException("확장자와 내용이 다른 파일입니다: " + fileName);
        }

        String path = subDir + "/" + namePrefix + "-" + UUID.randomUUID() + "." + extension;
        storage.cleanUpAfterTransaction(path, null);
        storage.write(path, file);
        return new StoredFile(fileName, path, file.getSize());
    }

    /** 저장된 파일. 없으면 null. */
    public Path find(String path) {
        return storage.find(path);
    }

    /** DB 가 확정된 뒤에 지운다. */
    public void deleteAfterCommit(String path) {
        storage.cleanUpAfterTransaction(null, path);
    }

    /**
     * 보여 줄 이름으로 다듬는다. 경로를 떼고, 보이지 않는 글자를 지운다.
     * 글자 방향을 뒤집는 문자를 넣으면 확장자를 다르게 보이게 할 수 있다.
     */
    private static String cleanName(String original) {
        // 맥에서 올린 한글 이름은 자모가 풀려 온다. 합쳐서 저장한다.
        String name = Normalizer.normalize(original == null ? "" : original, Normalizer.Form.NFC);
        name = name.substring(Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\')) + 1)
                .replaceAll("[\\p{Cc}\\p{Cf}]", "").trim();
        if (name.length() > MAX_NAME_LENGTH) {
            String tail = "." + extensionOf(name);
            if (tail.length() > 10) {
                throw new BadRequestException("파일 이름이 너무 깁니다.");
            }
            name = name.substring(0, MAX_NAME_LENGTH - tail.length()) + tail;
        }
        return name;
    }

    private static String extensionOf(String name) {
        return name.substring(name.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }

    private static byte[] readHead(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            return in.readNBytes(HEAD_BYTES);
        } catch (IOException e) {
            throw new BadRequestException("파일을 읽지 못했습니다.");
        }
    }

    private static boolean startsWith(byte[] head, int... signature) {
        if (head.length < signature.length) {
            return false;
        }
        for (int i = 0; i < signature.length; i++) {
            if ((head[i] & 0xFF) != signature[i]) {
                return false;
            }
        }
        return true;
    }
}
