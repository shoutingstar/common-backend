package com.ldh.backend.cmn.authhist.util;

import java.util.Set;

import com.ldh.backend.cmn.code.util.CodeNames;

/**
 * 접근권한 이력 코드값.
 * 코드값의 뜻은 여기서 정하고, 이름은 공통코드(cmn_code_detail)에서 읽는다.
 */
public final class AuthHistCode {

    /** 승인결과 - 아직 처리하지 않았다 */
    public static final String APRV_WAITING = "W";
    /** 승인결과 - 승인 */
    public static final String APRV_APPROVED = "A";
    /** 승인결과 - 반려 */
    public static final String APRV_REJECTED = "R";

    /** 승인결과의 공통코드ID. */
    private static final String CODE_ID = "APRV_RSLT";
    private static final Set<String> APRV_CODES = Set.of(APRV_WAITING, APRV_APPROVED, APRV_REJECTED);

    private AuthHistCode() {
    }

    /** 화면에 보여 줄 승인결과 이름. 모르는 코드면 코드값을 그대로 돌려준다. */
    public static String aprvName(String aprvRsltCd) {
        return CodeNames.name(CODE_ID, aprvRsltCd);
    }

    /** 조회 조건으로 쓸 승인결과. '전체'거나 모르는 값이면 null 이라 조건에서 빠진다. */
    public static String aprvRsltCdOrNull(String aprvRsltCd) {
        return aprvRsltCd != null && APRV_CODES.contains(aprvRsltCd) ? aprvRsltCd : null;
    }

    /** '일반사용자 / 인사담당'. 없는 쪽은 '-' 로 적는다. 권한명을 못 찾으면 코드라도 보여 준다. */
    public static String authLabel(String authNm, String authCd, String workAuthNm) {
        String account = authNm != null ? authNm : authCd;
        return (account == null ? "-" : account) + " / " + (workAuthNm == null ? "-" : workAuthNm);
    }
}
