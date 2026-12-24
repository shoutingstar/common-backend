package com.ldh.backend.cmn.inquiry.util;

import java.util.Set;

import com.ldh.backend.cmn.code.util.CodeNames;

/** 문의 처리상태코드. 코드값의 뜻은 여기서 정하고, 이름은 공통코드(cmn_code_detail)에서 읽는다. */
public final class InquiryStatus {

    /** 답변대기. 쓴 사람이 고치거나 지울 수 있다. */
    public static final String WAITING = "01";
    /** 답변완료. 관리자만 답변을 고칠 수 있다. */
    public static final String ANSWERED = "02";

    /** 문의 처리상태의 공통코드ID. */
    private static final String CODE_ID = "INQRY_STTS";
    private static final Set<String> CODES = Set.of(WAITING, ANSWERED);

    private InquiryStatus() {
    }

    /** 조회 조건으로 쓸 값. 비었거나 모르는 값이면 null 이라 조건에서 빠진다. */
    public static String validOrNull(String prcsSttsCd) {
        return prcsSttsCd != null && CODES.contains(prcsSttsCd) ? prcsSttsCd : null;
    }

    public static String name(String prcsSttsCd) {
        return CodeNames.name(CODE_ID, prcsSttsCd);
    }
}
