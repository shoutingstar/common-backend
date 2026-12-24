package com.ldh.backend.cmn.administcode.dto;

import com.ldh.backend.cmn.administcode.util.AdministCodeType;

/** 행정코드 조회 조건. 비워 둔 항목은 가리지 않는다. */
public record AdministCodeSearchRequest(
        String zoneSeCd,
        String keyword,
        String useYn,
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

    /** SQL 에 넣을 구분. 비었거나 모르는 값이면 null 이라 조건에서 빠진다. */
    public String zoneSeCdOrNull() {
        return AdministCodeType.isValidSe(zoneSeCd) ? zoneSeCd : null;
    }

    /** SQL 에 넣을 사용여부. Y·N 이 아니면 null 이라 조건에서 빠진다. */
    public String useYnOrNull() {
        return "Y".equals(useYn) || "N".equals(useYn) ? useYn : null;
    }

    /** 지역명 부분일치 검색어. LIKE 특수문자는 글자 그대로 찾게 '!' 를 붙인다. */
    public String namePatternOrNull() {
        return hasKeyword() ? "%" + escaped() + "%" : null;
    }

    /** 코드는 앞자리부터 뜻이 있으므로(시·도, 시·군·구 순) 앞부분만 맞춰 찾는다. */
    public String codePatternOrNull() {
        return hasKeyword() ? escaped() + "%" : null;
    }

    private boolean hasKeyword() {
        return keyword != null && !keyword.isBlank();
    }

    private String escaped() {
        return keyword.trim().replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }
}
