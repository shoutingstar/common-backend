package com.ldh.backend.cmn.user.dto;

import java.util.Locale;

import com.ldh.backend.cmn.user.util.AccountStatusCode;

/** 사용자 계정 조회 조건. 비워 둔 항목은 가리지 않는다. */
public record UserAccountSearchRequest(
        String authCd,
        String acntSttsCd,
        String loginId,
        Integer page,
        Integer size) {

    /** 한 쪽에 보여 줄 기본 건수. */
    public static final int DEFAULT_SIZE = 50;
    /** 한 번에 가져올 수 있는 최대 건수. 더 달라고 해도 이만큼만 준다. */
    public static final int MAX_SIZE = 200;

    public int pageOrFirst() {
        return page == null || page < 1 ? 1 : page;
    }

    public int sizeOrDefault() {
        if (size == null || size < 1) {
            return DEFAULT_SIZE;
        }
        return Math.min(size, MAX_SIZE);
    }

    /** SQL 에 넣을 권한코드. 비었으면 null 이라 조건에서 빠진다. */
    public String authCdOrNull() {
        return authCd == null || authCd.isBlank() ? null : authCd;
    }

    /** SQL 에 넣을 계정상태. 비었거나 모르는 값이면 null 이라 조건에서 빠진다. */
    public String acntSttsCdOrNull() {
        return AccountStatusCode.isValid(acntSttsCd) ? acntSttsCd : null;
    }

    /**
     * 아이디 부분일치 검색어. 대소문자를 가리지 않는다.
     * 아이디에 흔한 '_' 는 LIKE 에서 "아무 글자 하나" 라는 뜻이라 글자 그대로 찾게 '!' 를 붙인다.
     */
    public String loginIdPatternOrNull() {
        if (loginId == null || loginId.isBlank()) {
            return null;
        }
        String escaped = loginId.trim().toLowerCase(Locale.ROOT)
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
        return "%" + escaped + "%";
    }
}
