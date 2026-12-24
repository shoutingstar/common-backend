package com.ldh.backend.cmn.bbs.dto;

/** 게시글 조회 조건. keyword 는 제목·내용·작성자 이름의 일부다. */
public record BbsSearchRequest(String keyword, Integer page, Integer size) {

    /** 한 쪽에 보여 줄 기본 건수. */
    public static final int DEFAULT_SIZE = 20;
    /** 한 번에 가져올 수 있는 최대 건수. 더 달라고 해도 이만큼만 준다. */
    public static final int MAX_SIZE = 200;

    public int pageOrFirst() {
        return page == null || page < 1 ? 1 : page;
    }

    public int sizeOrDefault() {
        return size == null || size < 1 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
    }

    public long offset() {
        return (long) (pageOrFirst() - 1) * sizeOrDefault();
    }

    /** 부분일치 검색어. LIKE 특수문자는 글자 그대로 찾게 '!' 를 붙인다. */
    public String patternOrNull() {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }
        return "%" + keyword.trim().replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }
}
