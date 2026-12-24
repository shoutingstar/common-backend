package com.ldh.backend.cmn.administcode.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 행정코드 등록·수정 요청.
 * 출처·등록일시·수정일시는 서버가 정한다. 받지 않는다.
 */
public record AdministCodeRequest(
        @NotBlank(message = "구분을 선택하세요.")
        String zoneSeCd,

        @NotBlank(message = "행정코드를 입력하세요.")
        @Pattern(regexp = "^[0-9]{10}$", message = "행정코드는 숫자 10자리여야 합니다.")
        String zoneCd,

        @NotBlank(message = "지역명을 입력하세요.")
        @Size(max = 100, message = "지역명은 100자까지 입력할 수 있습니다.")
        String zoneNm,

        @Pattern(regexp = "^$|^[0-9]{10}$", message = "상위코드는 숫자 10자리여야 합니다.")
        String upperZoneCd,

        LocalDate creatDe,

        LocalDate ablDe,

        @Pattern(regexp = "^[YN]$", message = "사용여부는 Y 또는 N 이어야 합니다.")
        String useYn) {

    /** 상위코드를 비워 보내면 상위가 없는 것으로 둔다. */
    public String upperZoneCdOrNull() {
        return upperZoneCd == null || upperZoneCd.isBlank() ? null : upperZoneCd;
    }

    /** 사용여부를 비워 보내면 사용함으로 둔다. */
    public String useYnOrDefault() {
        return useYn == null || useYn.isBlank() ? "Y" : useYn;
    }
}
