package com.ldh.backend.cmn.user.util;

import java.util.Map;
import java.util.Set;

import com.ldh.backend.cmn.code.util.CodeNames;

/**
 * 계정상태 코드값 (cmn_user.acnt_stts_cd).
 * 코드값의 뜻은 여기서 정하고, 이름은 공통코드(cmn_code_detail)에서 읽는다.
 */
public final class AccountStatusCode {

    /** 정상. 이 상태만 로그인할 수 있다. */
    public static final String NORMAL = "01";
    /** 잠금. 비밀번호를 잇달아 틀리면 자동으로 잠긴다. 관리자가 정상으로 되돌려야 풀린다. */
    public static final String LOCKED = "02";
    /** 정지. 관리자가 직접 막은 계정이다. */
    public static final String SUSPENDED = "03";
    /** 승인대기. 이용 신청을 하고 관리자의 승인을 기다린다. */
    public static final String WAITING = "04";
    /** 승인반려. 이용 신청이 반려됐다. 같은 이메일로 다시 신청할 수 있다. */
    public static final String REJECTED = "05";

    /** 비밀번호를 잇달아 이만큼 틀리면 잠근다. */
    public static final int MAX_LOGIN_FAIL = 5;

    /** 계정상태의 공통코드ID. */
    private static final String CODE_ID = "ACNT_STTS";
    private static final Set<String> CODES = Set.of(NORMAL, LOCKED, SUSPENDED, WAITING, REJECTED);

    private AccountStatusCode() {
    }

    public static boolean isValid(String sttsCd) {
        return sttsCd != null && CODES.contains(sttsCd);
    }

    /** 이용 신청이 승인된 계정인지. 승인 전에는 계정 관리 화면에서 고치지 못한다. */
    public static boolean isApproved(String sttsCd) {
        return !WAITING.equals(sttsCd) && !REJECTED.equals(sttsCd);
    }

    /** 관리자가 계정 관리 화면에서 고를 수 있는 상태인지. 승인대기·반려는 이용 신청 처리로만 바뀐다. */
    public static boolean isAssignable(String sttsCd) {
        return isValid(sttsCd) && isApproved(sttsCd);
    }

    /** 계정상태의 한글명. 모르는 코드면 코드값을 그대로 돌려준다. */
    public static String name(String sttsCd) {
        return CodeNames.name(CODE_ID, sttsCd);
    }

    /** 상태 목록 (코드 → 한글명). 화면에 그대로 늘어놓으므로 순서를 지킨다. */
    public static Map<String, String> codes() {
        return CodeNames.of(CODE_ID);
    }
}
