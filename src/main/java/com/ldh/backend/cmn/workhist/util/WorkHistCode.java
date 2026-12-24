package com.ldh.backend.cmn.workhist.util;

import java.util.Map;

/**
 * 업무 이력 코드값.
 * 공통코드 테이블이 생기면 그때 옮긴다. 지금은 이 한 곳에만 둔다.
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

    /** 업무유형 */
    public static final String TYPE_CREATE = "C";
    public static final String TYPE_UPDATE = "U";
    public static final String TYPE_DELETE = "D";
    public static final String TYPE_DOWNLOAD = "E";

    /** 두 이력 테이블의 work_cn 이 VARCHAR(1000) 이다. */
    public static final int WORK_CN_MAX_LENGTH = 1000;

    /** 이 경로 아래 화면에서 한 일은 관리자 업무다. */
    private static final String ADMIN_PAGE_PREFIX = "/system/";

    private static final Map<String, String> INFO_NAMES = Map.ofEntries(
            Map.entry(INFO_SCHEDULE, "일정"),
            Map.entry(INFO_PROFILE, "회원정보"),
            Map.entry(INFO_ACCOUNT, "사용자계정"),
            Map.entry(INFO_AUTHORITY, "권한"),
            Map.entry(INFO_MENU, "메뉴"),
            Map.entry(INFO_PROGRAM, "프로그램"),
            Map.entry(INFO_DEPT, "부서"),
            Map.entry(INFO_JBPS, "직위"),
            Map.entry(INFO_HOLIDAY, "공휴일"),
            Map.entry(INFO_HIST, "이력"),
            Map.entry(INFO_WORK_AUTH, "업무권한"),
            Map.entry(INFO_USE_APLY, "이용신청"),
            Map.entry(INFO_ADMINIST_CODE, "행정코드"),
            Map.entry(INFO_BANNER, "배너"),
            Map.entry(INFO_INQUIRY, "문의"));

    private static final Map<String, String> TYPE_NAMES = Map.of(
            TYPE_CREATE, "등록",
            TYPE_UPDATE, "수정",
            TYPE_DELETE, "삭제",
            TYPE_DOWNLOAD, "다운로드");

    private WorkHistCode() {
    }

    /** 활동정보구분의 한글명. 모르는 코드면 코드값을 그대로 돌려준다. */
    public static String infoName(String infoSeCd) {
        return INFO_NAMES.getOrDefault(infoSeCd, infoSeCd);
    }

    /** 업무유형의 한글명. 모르는 코드면 코드값을 그대로 돌려준다. */
    public static String typeName(String workTypeCd) {
        return TYPE_NAMES.getOrDefault(workTypeCd, workTypeCd);
    }

    /** 관리자 업무인지. 누가 했는지가 아니라 어느 화면에서 하는 일인지로 가른다. */
    public static boolean isAdminPage(String pageUrl) {
        return pageUrl.startsWith(ADMIN_PAGE_PREFIX);
    }
}
