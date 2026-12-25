package com.ldh.backend.cmn.bbs.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import com.ldh.backend.cmn.bbs.util.BbsCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 게시글 등록·수정 요청. 작성자는 받지 않는다. 언제나 토큰에서 꺼낸 본인이다.
 *
 * topFix 부터 popupEndDe 까지는 공지사항에서만 쓰고 자유게시판에서는 버린다.
 *
 * @param topFix        목록 맨 위에 고정할지
 * @param ntcTyCd       공지유형 (01:일반, 02:긴급). 비우면 일반이다.
 * @param popup         메인화면에 팝업으로 띄울지. 띄우려면 기간을 모두 넣어야 한다.
 * @param popupBgngDe   팝업을 띄우는 첫날
 * @param popupEndDe    팝업을 띄우는 마지막 날. 이날까지 뜬다.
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

        @Pattern(regexp = "^0[12]$", message = "공지유형이 올바르지 않습니다.")
        String ntcTyCd,

        boolean popup,

        LocalDate popupBgngDe,

        LocalDate popupEndDe,

        List<Long> removeFileIds) {

    public String ntcTyCdOrDefault() {
        return ntcTyCd == null ? BbsCode.TY_NORMAL : ntcTyCd;
    }

    public Set<Long> removeFileIdSet() {
        return removeFileIds == null ? Set.of() : Set.copyOf(removeFileIds);
    }
}
