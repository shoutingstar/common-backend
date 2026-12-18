package com.ldh.backend.cmn.schedule.util;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 일정구분코드.
 *
 * 전자정부 표준프레임워크 공통컴포넌트는 일정을 개인·부서·전체로 나눠 관리한다
 * (COMTNSCHDULINFO.SCHDUL_SE). 이 저장소에는 부서가 없어 개인과 전사공용 둘만 둔다.
 * 부서 기능이 생기면 여기에 구분을 하나 더하고 테이블에 부서 컬럼을 더하면 된다.
 */
public final class ScheduleCode {

    /** 개인일정. 올린 사람만 보고 고친다. */
    public static final String SE_PERSONAL = "01";
    /** 전사공용일정. 모두가 보고 관리자만 고친다. */
    public static final String SE_COMPANY = "02";

    private static final Map<String, String> SE_NAMES = new LinkedHashMap<>();

    static {
        SE_NAMES.put(SE_PERSONAL, "개인일정");
        SE_NAMES.put(SE_COMPANY, "전사공용일정");
    }

    private ScheduleCode() {
    }

    public static boolean isValidSeCode(String seCode) {
        return SE_NAMES.containsKey(seCode);
    }

    /** 일정구분코드의 한글명. 모르는 코드면 코드값을 그대로 돌려준다. */
    public static String seName(String seCode) {
        return SE_NAMES.getOrDefault(seCode, seCode);
    }

    /** 고를 수 있는 일정구분 목록 (코드 → 한글명). */
    public static Map<String, String> seCodes() {
        return Map.copyOf(SE_NAMES);
    }
}
