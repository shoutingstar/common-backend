package com.ldh.backend.cmn.code.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 공통코드 등록·수정 요청.
 * 시스템코드 여부는 받지 않는다. 화면에서 등록한 것은 언제나 일반 코드다.
 */
public record CodeRequest(
        @NotBlank(message = "코드ID를 입력하세요.")
        @Size(max = 30, message = "코드ID는 30자까지 입력할 수 있습니다.")
        @Pattern(regexp = "^[A-Z][A-Z0-9_]*$", message = "코드ID는 영문 대문자로 시작하고 영문 대문자·숫자·_ 만 쓸 수 있습니다.")
        String codeId,

        @NotBlank(message = "코드명을 입력하세요.")
        @Size(max = 100, message = "코드명은 100자까지 입력할 수 있습니다.")
        String codeNm,

        @Size(max = 300, message = "설명은 300자까지 입력할 수 있습니다.")
        String codeDc,

        @Min(value = 0, message = "정렬순서는 0 이상이어야 합니다.")
        @Max(value = 9999, message = "정렬순서는 9999 이하여야 합니다.")
        Integer codeOrdr,

        @Pattern(regexp = "^[YN]$", message = "사용여부는 Y 또는 N 이어야 합니다.")
        String useYn) {

    /** 정렬순서를 비워 보내면 0 으로 둔다. */
    public int codeOrdrOrZero() {
        return codeOrdr == null ? 0 : codeOrdr;
    }

    /** 사용여부를 비워 보내면 사용함으로 둔다. */
    public String useYnOrDefault() {
        return useYn == null ? "Y" : useYn;
    }
}
