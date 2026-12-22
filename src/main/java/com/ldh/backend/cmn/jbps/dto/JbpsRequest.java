package com.ldh.backend.cmn.jbps.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 직위 등록·수정 요청.
 * 등록일시·수정일시는 서버가 찍는다. 받지 않는다.
 */
public record JbpsRequest(
        @NotBlank(message = "직위코드를 입력하세요.")
        @Size(max = 30, message = "직위코드는 30자까지 입력할 수 있습니다.")
        @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "직위코드는 영문·숫자·-·_ 만 쓸 수 있습니다.")
        String jbpsCd,

        @NotBlank(message = "직위명을 입력하세요.")
        @Size(max = 100, message = "직위명은 100자까지 입력할 수 있습니다.")
        String jbpsNm,

        @Size(max = 300, message = "직위설명은 300자까지 입력할 수 있습니다.")
        String jbpsDc,

        Integer jbpsOrdr,

        @Pattern(regexp = "^[YN]$", message = "사용여부는 Y 또는 N 이어야 합니다.")
        String useYn) {

    /** 정렬순서를 비워 보내면 0 으로 둔다. */
    public int jbpsOrdrOrZero() {
        return jbpsOrdr == null ? 0 : jbpsOrdr;
    }

    /** 사용여부를 비워 보내면 사용함으로 둔다. */
    public String useYnOrDefault() {
        return useYn == null || useYn.isBlank() ? "Y" : useYn;
    }
}
