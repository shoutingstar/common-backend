package com.ldh.backend.cmn.administcode.dto;

import java.util.List;

/** 행정코드 목록 한 쪽. */
public record AdministCodePageResponse(
        List<AdministCodeResponse> content,
        int page,
        int size,
        long totalCount,
        int totalPages) {

    public static AdministCodePageResponse of(List<AdministCodeResponse> content, int page, int size,
            long totalCount) {
        // 0 건이어도 1쪽은 있는 것으로 둔다. 화면에서 "0 / 0 쪽" 이 뜨지 않게 하려는 것이다.
        int totalPages = Math.max(1, (int) Math.ceil((double) totalCount / size));
        return new AdministCodePageResponse(content, page, size, totalCount, totalPages);
    }
}
