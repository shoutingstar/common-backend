package com.ldh.backend.cmn.stplat.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** 약관 사용여부 변경 요청. */
public record StplatUseRequest(
        @NotNull(message = "사용여부를 입력하세요.")
        @Pattern(regexp = "[YN]", message = "사용여부는 Y 또는 N 이어야 합니다.")
        String useYn) {
}
