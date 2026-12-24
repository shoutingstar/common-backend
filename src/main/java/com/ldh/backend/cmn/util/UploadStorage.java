package com.ldh.backend.cmn.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import com.ldh.backend.cmn.exception.BadRequestException;

/**
 * 업로드 폴더(app.upload.root)에 파일을 쓰고 찾고 지운다. ImageStore 와 AttachFileStore 가 함께 쓴다.
 * 무엇을 받을지는 두 저장소가 정하고, 여기서는 폴더 밖으로 나가지 않게만 지킨다.
 */
@Component
class UploadStorage {

    private static final Logger log = LoggerFactory.getLogger(UploadStorage.class);

    private final Path root;

    UploadStorage(@Value("${app.upload.root:./upload}") String uploadRoot) {
        this.root = Path.of(uploadRoot).toAbsolutePath().normalize();
    }

    /** 새 파일을 쓴다. relativePath 는 서버가 지은 값이어야 한다. */
    void write(String relativePath, MultipartFile file) {
        Path target = resolveInsideRoot(relativePath);
        try (InputStream in = file.getInputStream()) {
            Files.createDirectories(target.getParent());
            // 이름이 UUID 라 겹칠 일이 없다. 만에 하나 겹치면 덮어쓰지 않고 실패한다.
            Files.copy(in, target);
        } catch (IOException e) {
            log.error("파일을 저장하지 못했다. path={}", target, e);
            throw new UncheckedIOException(e);
        }
    }

    /** 저장된 파일의 실제 경로. 경로가 비었거나 파일이 없으면 null. */
    Path find(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) {
            return null;
        }
        Path target = resolveInsideRoot(relativePath);
        if (!Files.isRegularFile(target)) {
            log.warn("DB 에는 있는데 파일이 없다. path={}", relativePath);
            return null;
        }
        return target;
    }

    /** 실패해도 본 작업을 막지는 않는다. */
    void deleteQuietly(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) {
            return;
        }
        try {
            Files.deleteIfExists(resolveInsideRoot(relativePath));
        } catch (IOException | BadRequestException e) {
            log.warn("파일을 지우지 못했다. path={}", relativePath, e);
        }
    }

    /**
     * 파일은 트랜잭션이 되돌려 주지 않는다. DB 가 확정된 뒤에 쓰지 않게 된 쪽을 지운다.
     * 확정됐으면 옛 파일을, 되돌려졌으면 방금 저장한 파일을 지운다. 없는 쪽은 null 로 둔다.
     */
    void cleanUpAfterTransaction(String newPath, String oldPath) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                deleteQuietly(status == STATUS_COMMITTED ? oldPath : newPath);
            }
        });
    }

    /**
     * 상대경로를 업로드 루트 아래 실제 경로로 바꾼다.
     * 정규화한 결과가 루트를 벗어나면 막는다. (DB 값이 오염된 경우까지 대비한 이중 확인)
     */
    private Path resolveInsideRoot(String relativePath) {
        Path target = root.resolve(relativePath).normalize();
        if (!target.startsWith(root)) {
            log.error("업로드 루트를 벗어나는 경로가 들어왔다. path={}", relativePath);
            throw new BadRequestException("잘못된 파일 경로입니다.");
        }
        return target;
    }
}
