package com.ldh.backend.cmn.authhist.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** 이용 신청을 승인하거나 반려하는 요청. 반려할 때는 처리 사유가 있어야 한다. */
public record UseAplyRsltRequest(
        @NotBlank(message = "승인 또는 반려를 선택하세요.")
        @Pattern(regexp = "^[AR]$", message = "승인 결과가 올바르지 않습니다.")
        String aprvRsltCd,

        @Size(max = 200, message = "처리 사유는 200자까지 입력할 수 있습니다.")
        String prcsRsn) {
}
