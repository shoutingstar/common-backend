package com.ldh.backend.cmn.workhist.util;

import com.ldh.backend.cmn.code.util.CodeNames;

/**
 * 업무 이력 코드값.
 * 코드값의 뜻은 여기서 정하고, 이름은 공통코드(cmn_code_detail)에서 읽는다.
 */
public final class WorkHistCode {

    /** 활동정보구분. 무엇을 다뤘는지 */
    public static final String INFO_SCHEDULE = "01";
    public static final String INFO_PROFILE = "02";
    public static final String INFO_ACCOUNT = "03";
    public static final String INFO_AUTHORITY = "04";
    public static final String INFO_MENU = "05";
    public static final String INFO_PROGRAM = "06";
    public static final String INFO_DEPT = "07";
    public static final String INFO_JBPS = "08";
    public static final String INFO_HOLIDAY = "09";
    public static final String INFO_HIST = "10";
    public static final String INFO_WORK_AUTH = "11";
    public static final String INFO_USE_APLY = "12";
    public static final String INFO_ADMINIST_CODE = "13";
    public static final String INFO_BANNER = "14";
    public static final String INFO_INQUIRY = "15";
    public static final String INFO_CODE = "16";
    public static final String INFO_BBS = "17";
    public static final String INFO_STPLAT = "18";

    /** 업무유형 */
    public static final String TYPE_CREATE = "C";
    public static final String TYPE_UPDATE = "U";
    public static final String TYPE_DELETE = "D";
    public static final String TYPE_DOWNLOAD = "E";

    /** 두 이력 테이블의 work_cn 이 VARCHAR(1000) 이다. */
    public static final int WORK_CN_MAX_LENGTH = 1000;

    /** 이 경로 아래 화면에서 한 일은 관리자 업무다. */
    private static final String ADMIN_PAGE_PREFIX = "/system/";

    /** 활동정보구분과 업무유형의 공통코드ID. */
    private static final String INFO_CODE_ID = "WORK_INFO_SE";
    private static final String TYPE_CODE_ID = "WORK_TYPE";

    private WorkHistCode() {
    }

    /** 활동정보구분의 한글명. 모르는 코드면 코드값을 그대로 돌려준다. */
    public static String infoName(String infoSeCd) {
        return CodeNames.name(INFO_CODE_ID, infoSeCd);
    }

    /** 업무유형의 한글명. 모르는 코드면 코드값을 그대로 돌려준다. */
    public static String typeName(String workTypeCd) {
        return CodeNames.name(TYPE_CODE_ID, workTypeCd);
    }

    /** 관리자 업무인지. 누가 했는지가 아니라 어느 화면에서 하는 일인지로 가른다. */
    public static boolean isAdminPage(String pageUrl) {
        return pageUrl.startsWith(ADMIN_PAGE_PREFIX);
    }
}
