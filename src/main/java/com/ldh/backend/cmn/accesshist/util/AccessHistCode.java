package com.ldh.backend.cmn.accesshist.util;

/**
 * 접속이력 코드값.
 * 공통코드 테이블이 생기면 그때 옮긴다. 지금은 이 한 곳에만 둔다.
 */
public final class AccessHistCode {

    /** 로그인결과 - 성공 */
    public static final String RSLT_SUCCESS = "S";
    /** 로그인결과 - 실패 */
    public static final String RSLT_FAIL = "F";

    /** 조회 조건에서 결과를 가리지 않을 때 쓰는 값. */
    public static final String RSLT_ALL = "ALL";

    /** 실패사유 - 그런 아이디가 없다 */
    public static final String FAIL_NO_SUCH_ID = "존재하지 않는 아이디";
    /** 실패사유 - 비밀번호가 틀렸다 */
    public static final String FAIL_WRONG_PASSWORD = "비밀번호 불일치";
    /** 실패사유 - 비밀번호를 여러 번 틀려 잠긴 계정이다 */
    public static final String FAIL_LOCKED_USER = "잠긴 계정";
    /** 실패사유 - 정지된 계정이다 */
    public static final String FAIL_INACTIVE_USER = "사용할 수 없는 계정";

    /** cmn_access_hist.fail_rsn 이 VARCHAR(200) 이다. */
    public static final int FAIL_RSN_MAX_LENGTH = 200;

    private AccessHistCode() {
    }

    /** 조회 조건으로 넘어온 결과값이 쓸 수 있는 값인지. */
    public static boolean isSearchable(String rsltCd) {
        return RSLT_SUCCESS.equals(rsltCd) || RSLT_FAIL.equals(rsltCd);
    }

    /** 화면에 보여 줄 결과 이름. */
    public static String rsltName(String rsltCd) {
        if (RSLT_SUCCESS.equals(rsltCd)) {
            return "성공";
        }
        if (RSLT_FAIL.equals(rsltCd)) {
            return "실패";
        }
        return rsltCd;
    }
}
