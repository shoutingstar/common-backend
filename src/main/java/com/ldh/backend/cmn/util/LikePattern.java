package com.ldh.backend.cmn.util;

/** 부분일치 검색어를 만든다. SQL 에는 {@code LIKE #{pattern} ESCAPE '!'} 로 쓴다. */
public final class LikePattern {

    private LikePattern() {
    }

    /** '%검색어%'. LIKE 특수문자는 글자 그대로 찾게 '!' 를 붙인다. 비었으면 null 이라 조건에서 빠진다. */
    public static String containsOrNull(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }
        return "%" + keyword.trim().replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }
}
