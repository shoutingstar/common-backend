package com.ldh.backend.cmn.inquiry.util;

import java.util.Map;

/** 문의 처리상태코드. */
public final class InquiryStatus {

    /** 답변대기. 쓴 사람이 고치거나 지울 수 있다. */
    public static final String WAITING = "01";
    /** 답변완료. 관리자만 답변을 고칠 수 있다. */
    public static final String ANSWERED = "02";

    private static final Map<String, String> NAMES = Map.of(WAITING, "답변대기", ANSWERED, "답변완료");

    private InquiryStatus() {
    }

    /** 조회 조건으로 쓸 값. 비었거나 모르는 값이면 null 이라 조건에서 빠진다. */
    public static String validOrNull(String prcsSttsCd) {
        return prcsSttsCd != null && NAMES.containsKey(prcsSttsCd) ? prcsSttsCd : null;
    }

    public static String name(String prcsSttsCd) {
        return NAMES.getOrDefault(prcsSttsCd, prcsSttsCd);
    }
}
