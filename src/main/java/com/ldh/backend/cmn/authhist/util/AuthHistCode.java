package com.ldh.backend.cmn.authhist.util;

import java.util.Map;

/**
 * 접근권한 이력 코드값.
 * 공통코드 테이블이 생기면 그때 옮긴다. 지금은 이 한 곳에만 둔다.
 */
public final class AuthHistCode {

    /** 승인결과 - 아직 처리하지 않았다 */
    public static final String APRV_WAITING = "W";
    /** 승인결과 - 승인 */
    public static final String APRV_APPROVED = "A";
    /** 승인결과 - 반려 */
    public static final String APRV_REJECTED = "R";

    private static final Map<String, String> APRV_NAMES = Map.of(
            APRV_WAITING, "승인대기",
            APRV_APPROVED, "승인",
            APRV_REJECTED, "반려");

    private AuthHistCode() {
    }

    /** 화면에 보여 줄 승인결과 이름. 모르는 코드면 코드값을 그대로 돌려준다. */
    public static String aprvName(String aprvRsltCd) {
        return APRV_NAMES.getOrDefault(aprvRsltCd, aprvRsltCd);
    }

    /** 조회 조건으로 쓸 승인결과. '전체'거나 모르는 값이면 null 이라 조건에서 빠진다. */
    public static String aprvRsltCdOrNull(String aprvRsltCd) {
        return aprvRsltCd != null && APRV_NAMES.containsKey(aprvRsltCd) ? aprvRsltCd : null;
    }

    /** '일반사용자 / 인사담당'. 없는 쪽은 '-' 로 적는다. 권한명을 못 찾으면 코드라도 보여 준다. */
    public static String authLabel(String authNm, String authCd, String workAuthNm) {
        String account = authNm != null ? authNm : authCd;
        return (account == null ? "-" : account) + " / " + (workAuthNm == null ? "-" : workAuthNm);
    }
}
