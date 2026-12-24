package com.ldh.backend.cmn.banner.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 배너 등록·수정 요청. 이미지는 따로 파일로 받는다.
 */
public record BannerRequest(
        @NotBlank(message = "배너명을 입력하세요.")
        @Size(max = 100, message = "배너명은 100자까지 입력할 수 있습니다.")
        String bannerNm,

        // javascript: 같은 주소를 넣으면 누른 사람의 화면에서 스크립트가 돈다. 그래서 두 모양만 받는다.
        // '//' 와 '/\' 는 사이트 안 경로처럼 보여도 브라우저가 다른 사이트로 보내므로 막는다.
        @Size(max = 500, message = "링크 주소는 500자까지 입력할 수 있습니다.")
        @Pattern(regexp = "^$|^https?://[^\\s\\\\]+$|^/(?!/)[^\\s\\\\]*$",
                message = "링크 주소는 http://, https:// 또는 / 로 시작해야 합니다.")
        String linkUrl,

        @Size(max = 300, message = "배너설명은 300자까지 입력할 수 있습니다.")
        String bannerDc,

        @Min(value = 0, message = "정렬순서는 0 이상이어야 합니다.")
        @Max(value = 9999, message = "정렬순서는 9999 까지 입력할 수 있습니다.")
        Integer bannerOrdr,

        LocalDate bgngDe,

        LocalDate endDe,

        @Pattern(regexp = "^[YN]$", message = "사용여부는 Y 또는 N 이어야 합니다.")
        String useYn) {

    /** 링크를 비워 보내면 누를 수 없는 배너로 둔다. */
    public String linkUrlOrNull() {
        return linkUrl == null || linkUrl.isBlank() ? null : linkUrl;
    }

    /** 정렬순서를 비워 보내면 0 으로 둔다. */
    public int bannerOrdrOrZero() {
        return bannerOrdr == null ? 0 : bannerOrdr;
    }

    /** 사용여부를 비워 보내면 사용함으로 둔다. */
    public String useYnOrDefault() {
        return useYn == null || useYn.isBlank() ? "Y" : useYn;
    }
}
