package com.ldh.backend.cmn.accesshist.dto;

import java.util.List;

/** 접속이력 목록 한 쪽. */
public record AccessHistPageResponse(
        List<AccessHistResponse> content,
        int page,
        int size,
        long totalCount,
        int totalPages) {

    public static AccessHistPageResponse of(List<AccessHistResponse> content, int page, int size,
            long totalCount) {
        // 0 건이어도 1쪽은 있는 것으로 둔다. 화면에서 "0 / 0 쪽" 이 뜨지 않게 하려는 것이다.
        int totalPages = Math.max(1, (int) Math.ceil((double) totalCount / size));
        return new AccessHistPageResponse(content, page, size, totalCount, totalPages);
    }
}
