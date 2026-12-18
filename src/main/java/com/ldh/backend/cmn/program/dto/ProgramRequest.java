package com.ldh.backend.cmn.program.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** 프로그램 등록·수정 요청. */
public record ProgramRequest(
        @NotBlank(message = "프로그램명을 입력하세요.") @Size(max = 100) String programNm,
        @NotBlank(message = "프로그램 URL 을 입력하세요.")
        @Size(max = 300)
        @Pattern(regexp = "^/.*", message = "프로그램 URL 은 / 로 시작해야 합니다.")
        String programUrl,
        @Size(max = 300) String programDc,
        String useYn) {

    public String useYnOrDefault() {
        return "N".equals(useYn) ? "N" : "Y";
    }
}
