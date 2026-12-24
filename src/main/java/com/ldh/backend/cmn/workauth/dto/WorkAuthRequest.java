package com.ldh.backend.cmn.workauth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 업무권한 등록·수정 요청.
 * 등록일시·수정일시는 서버가 찍는다. 받지 않는다.
 */
public record WorkAuthRequest(
        @NotBlank(message = "업무권한코드를 입력하세요.")
        @Size(max = 30, message = "업무권한코드는 30자까지 입력할 수 있습니다.")
        @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "업무권한코드는 영문·숫자·-·_ 만 쓸 수 있습니다.")
        String workAuthCd,

        @NotBlank(message = "업무권한명을 입력하세요.")
        @Size(max = 100, message = "업무권한명은 100자까지 입력할 수 있습니다.")
        String workAuthNm,

        @Size(max = 300, message = "업무권한설명은 300자까지 입력할 수 있습니다.")
        String workAuthDc,

        Integer workAuthOrdr,

        @Pattern(regexp = "^[YN]$", message = "사용여부는 Y 또는 N 이어야 합니다.")
        String useYn) {

    /** 정렬순서를 비워 보내면 0 으로 둔다. */
    public int workAuthOrdrOrZero() {
        return workAuthOrdr == null ? 0 : workAuthOrdr;
    }

    /** 사용여부를 비워 보내면 사용함으로 둔다. */
    public String useYnOrDefault() {
        return useYn == null || useYn.isBlank() ? "Y" : useYn;
    }
}
