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

    /** 인증단계 - 1차 (아이디·비밀번호). 지금 로그인은 여기서 끝난다. */
    public static final String STEP_FIRST = "01";
    /** 인증단계 - 2차. 아직 2차 인증이 없어 쌓이지 않는다. 붙이게 되면 이 값을 적는다. */
    public static final String STEP_SECOND = "02";

    /** 개인정보 처리유형 - 조회 */
    public static final String PRCS_READ = "R";
    /** 개인정보 처리유형 - 수정 */
    public static final String PRCS_UPDATE = "U";
    /** 개인정보 처리유형 - 다운로드 */
    public static final String PRCS_DOWNLOAD = "D";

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

    /** 실패사유 - 이용 신청이 아직 승인되지 않았다 */
    public static final String FAIL_WAITING_USER = "승인 대기 중인 계정";

    /** 실패사유 - 이용 신청이 반려됐다 */
    public static final String FAIL_REJECTED_USER = "승인이 반려된 계정";

    /** 접속 실패사유 - 관리자 화면을 일반사용자가 열었다 */
    public static final String FAIL_NO_PERMISSION = "접근 권한 없음";
    /** 처리 실패사유 - 입력값이 잘못됐다 */
    public static final String FAIL_BAD_REQUEST = "잘못된 요청";
    /** 처리 실패사유 - 예상하지 못한 오류. 자세한 내용은 서버 로그에만 남긴다 */
    public static final String FAIL_SERVER_ERROR = "서버 오류";

    /** 이력 테이블들의 fail_rsn 이 VARCHAR(200) 이다. */
    public static final int FAIL_RSN_MAX_LENGTH = 200;

    private AccessHistCode() {
    }

    /** 조회 조건으로 넘어온 결과값이 쓸 수 있는 값인지. */
    public static boolean isSearchable(String rsltCd) {
        return RSLT_SUCCESS.equals(rsltCd) || RSLT_FAIL.equals(rsltCd);
    }

    /** 컬럼 길이를 넘으면 자른다. 기록 때문에 원래 하려던 일이 깨지면 안 된다. */
    public static String cut(String value, int maxLength) {
        return value == null || value.length() <= maxLength ? value : value.substring(0, maxLength);
    }

    /** 화면에 보여 줄 인증단계 이름. */
    public static String stepName(String stepCd) {
        if (STEP_FIRST.equals(stepCd)) {
            return "1차 인증";
        }
        if (STEP_SECOND.equals(stepCd)) {
            return "2차 인증";
        }
        return stepCd;
    }

    /** 화면에 보여 줄 개인정보 처리유형 이름. */
    public static String prcsTypeName(String prcsTypeCd) {
        if (PRCS_READ.equals(prcsTypeCd)) {
            return "조회";
        }
        if (PRCS_UPDATE.equals(prcsTypeCd)) {
            return "수정";
        }
        if (PRCS_DOWNLOAD.equals(prcsTypeCd)) {
            return "다운로드";
        }
        return prcsTypeCd;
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
