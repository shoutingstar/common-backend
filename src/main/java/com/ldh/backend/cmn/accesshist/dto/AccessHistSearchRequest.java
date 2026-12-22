package com.ldh.backend.cmn.accesshist.dto;

import java.time.LocalDate;

import com.ldh.backend.cmn.accesshist.util.AccessHistCode;

/**
 * 접속이력 조회 조건.
 *
 * 기간은 날짜로 받는다. 시작일 00:00:00 부터 종료일 23:59:59 까지로 넓혀서 쓴다.
 * 권한·결과는 비워 두면 가리지 않는다.
 */
public record AccessHistSearchRequest(
        LocalDate fromDe,
        LocalDate toDe,
        String authCd,
        String loginRslt,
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

    /**
     * SQL 에 넣을 결과코드.
     * '전체'(ALL) 거나 알 수 없는 값이면 null 이라 조건에서 빠진다.
     */
    public String loginRsltCdOrNull() {
        return AccessHistCode.isSearchable(loginRslt) ? loginRslt : null;
    }
}
