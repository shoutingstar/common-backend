package com.ldh.backend.cmn.inquiry.util;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.ldh.backend.cmn.util.ImageStore.StoredImage;

/** 첨부 이미지 응답. 본인용과 관리자용이 같은 헤더로 내려가게 한 곳에 둔다. */
public final class InquiryImageResponse {

    private InquiryImageResponse() {
    }

    /**
     * Content-Type 은 파일 내용으로 판정한 값을 직접 달고 nosniff 를 붙인다.
     * 1:1 문의에 붙은 것이라 브라우저에 남기지 않는다.
     */
    public static ResponseEntity<byte[]> of(StoredImage image) {
        if (image == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.contentType()))
                .header("X-Content-Type-Options", "nosniff")
                .header("Content-Disposition", "inline")
                .cacheControl(CacheControl.noStore())
                .body(image.bytes());
    }
}
