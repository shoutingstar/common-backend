package com.ldh.backend.cmn.code.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** 상세코드 등록·수정 요청. 어느 공통코드 밑인지는 경로로 받는다. */
public record CodeDetailRequest(
        @NotBlank(message = "상세코드를 입력하세요.")
        @Size(max = 30, message = "상세코드는 30자까지 입력할 수 있습니다.")
        @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "상세코드는 영문·숫자·-·_ 만 쓸 수 있습니다.")
        String dtlCd,

        @NotBlank(message = "상세코드명을 입력하세요.")
        @Size(max = 100, message = "상세코드명은 100자까지 입력할 수 있습니다.")
        String dtlNm,

        @Size(max = 300, message = "설명은 300자까지 입력할 수 있습니다.")
        String dtlDc,

        @Min(value = 0, message = "정렬순서는 0 이상이어야 합니다.")
        @Max(value = 9999, message = "정렬순서는 9999 이하여야 합니다.")
        Integer dtlOrdr,

        @Pattern(regexp = "^[YN]$", message = "사용여부는 Y 또는 N 이어야 합니다.")
        String useYn) {

    /** 정렬순서를 비워 보내면 0 으로 둔다. */
    public int dtlOrdrOrZero() {
        return dtlOrdr == null ? 0 : dtlOrdr;
    }

    /** 사용여부를 비워 보내면 사용함으로 둔다. */
    public String useYnOrDefault() {
        return useYn == null ? "Y" : useYn;
    }
}
