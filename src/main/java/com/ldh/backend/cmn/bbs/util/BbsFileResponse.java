package com.ldh.backend.cmn.bbs.util;

import java.nio.charset.StandardCharsets;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.ldh.backend.cmn.bbs.dto.BbsFileDownload;

/** 첨부파일 응답. 두 게시판이 같은 헤더로 내려주게 한 곳에 모았다. */
public final class BbsFileResponse {

    private BbsFileResponse() {
    }

    /** 형식과 상관없이 늘 내려받게 한다. 브라우저가 올린 파일을 이 사이트의 문서로 열지 않게 하려는 것이다. */
    public static ResponseEntity<Resource> of(BbsFileDownload file) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header("X-Content-Type-Options", "nosniff")
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(file.fileName(), StandardCharsets.UTF_8).build().toString())
                .cacheControl(CacheControl.noStore())
                .body(new FileSystemResource(file.path()));
    }
}
