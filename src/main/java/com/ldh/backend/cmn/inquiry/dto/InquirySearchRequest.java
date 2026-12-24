package com.ldh.backend.cmn.inquiry.dto;

import com.ldh.backend.cmn.inquiry.util.InquiryStatus;

/** 문의 조회 조건. 비워 둔 항목은 가리지 않는다. */
public record InquirySearchRequest(String prcsSttsCd, String keyword, Integer page, Integer size) {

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

    public String prcsSttsCdOrNull() {
        return InquiryStatus.validOrNull(prcsSttsCd);
    }

    /** 부분일치 검색어. LIKE 특수문자는 글자 그대로 찾게 '!' 를 붙인다. */
    public String patternOrNull() {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }
        return "%" + keyword.trim().replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }
}
