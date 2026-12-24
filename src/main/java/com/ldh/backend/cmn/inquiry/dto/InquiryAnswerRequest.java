package com.ldh.backend.cmn.inquiry.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 문의 답변 요청.
 *
 * @param prcsSttsCd 답변을 쓰기 시작할 때 화면에 보이던 처리상태. 그 사이 다른 관리자가 답변했으면 덮어쓰지 않는다.
 */
public record InquiryAnswerRequest(
        @NotBlank(message = "답변 내용을 입력하세요.")
        @Size(max = 2000, message = "답변은 2000자까지 입력할 수 있습니다.")
        String answerCn,

        @NotBlank(message = "처리상태가 없습니다.")
        @Pattern(regexp = "^(01|02)$", message = "처리상태는 01 또는 02 여야 합니다.")
        String prcsSttsCd) {
}
