package com.ldh.backend.cmn.menu.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 메뉴 등록·수정 요청. */
public record MenuRequest(
        Long upperMenuId,
        Long programId,
        @NotBlank(message = "메뉴명을 입력하세요.") @Size(max = 100) String menuNm,
        Integer menuOrdr,
        @Size(max = 300) String menuDc,
        String useYn) {

    /** 정렬순서를 지정하지 않으면 0 으로 둔다. */
    public int menuOrdrOrDefault() {
        return menuOrdr == null ? 0 : menuOrdr;
    }

    /** 사용여부를 지정하지 않으면 사용으로 둔다. */
    public String useYnOrDefault() {
        return "N".equals(useYn) ? "N" : "Y";
    }
}
