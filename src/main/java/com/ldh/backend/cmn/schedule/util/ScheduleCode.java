package com.ldh.backend.cmn.schedule.util;

import java.util.Map;
import java.util.Set;

import com.ldh.backend.cmn.code.util.CodeNames;

/**
 * 일정구분코드.
 *
 * 전자정부 표준프레임워크 공통컴포넌트는 일정을 개인·부서·전체로 나눠 관리한다
 * (COMTNSCHDULINFO.SCHDUL_SE). 이 저장소에는 부서가 없어 개인과 전사공용 둘만 둔다.
 * 부서 기능이 생기면 여기에 구분을 하나 더하고 테이블에 부서 컬럼을 더하면 된다.
 *
 * 코드값의 뜻은 여기서 정하고, 이름은 공통코드(cmn_code_detail)에서 읽는다.
 */
public final class ScheduleCode {

    /** 개인일정. 올린 사람만 보고 고친다. */
    public static final String SE_PERSONAL = "01";
    /** 전사공용일정. 모두가 보고 관리자만 고친다. */
    public static final String SE_COMPANY = "02";

    /** 일정구분의 공통코드ID. */
    private static final String CODE_ID = "SCHDL_SE";
    private static final Set<String> SE_CODES = Set.of(SE_PERSONAL, SE_COMPANY);

    private ScheduleCode() {
    }

    public static boolean isValidSeCode(String seCode) {
        return seCode != null && SE_CODES.contains(seCode);
    }

    /** 일정구분코드의 한글명. 모르는 코드면 코드값을 그대로 돌려준다. */
    public static String seName(String seCode) {
        return CodeNames.name(CODE_ID, seCode);
    }

    /** 고를 수 있는 일정구분 목록 (코드 → 한글명). */
    public static Map<String, String> seCodes() {
        return CodeNames.of(CODE_ID);
    }
}
