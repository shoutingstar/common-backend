package com.ldh.backend.cmn.bbs.dto;

import java.util.List;
import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 게시글 등록·수정 요청. 작성자는 받지 않는다. 언제나 토큰에서 꺼낸 본인이다.
 *
 * @param topFix        목록 맨 위에 고정할지. 공지사항에서만 쓰고 자유게시판에서는 버린다.
 * @param removeFileIds 뗄 첨부파일 번호. 수정할 때만 쓴다.
 */
public record BbsRequest(
        @NotBlank(message = "제목을 입력하세요.")
        @Size(max = 200, message = "제목은 200자까지 입력할 수 있습니다.")
        String bbsSj,

        @NotBlank(message = "내용을 입력하세요.")
        @Size(max = 10000, message = "내용은 10,000자까지 입력할 수 있습니다.")
        String bbsCn,

        boolean topFix,

        List<Long> removeFileIds) {

    public Set<Long> removeFileIdSet() {
        return removeFileIds == null ? Set.of() : Set.copyOf(removeFileIds);
    }
}
