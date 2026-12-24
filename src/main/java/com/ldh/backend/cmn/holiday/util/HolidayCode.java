package com.ldh.backend.cmn.holiday.util;

import java.util.Map;
import java.util.Set;

import com.ldh.backend.cmn.code.util.CodeNames;

/**
 * 휴일구분코드와 출처구분코드.
 *
 * 전자정부 표준프레임워크 공통컴포넌트는 휴일구분을 공통코드 COM017
 * (01 법정휴일 / 02 법정공휴일 / 03 임시공휴일)로 관리한다.
 * 코드값의 뜻은 여기서 정하고, 이름은 공통코드(cmn_code_detail)에서 읽는다.
 *
 * 회사가 직접 정하는 휴일(창립기념일, 단체 휴무 등)을 담으려고 03 을 더했다.
 */
public final class HolidayCode {

    /** 법정공휴일. 공공데이터 API 로 가져오는 것이 이것이다. */
    public static final String SE_STATUTORY = "01";
    /** 임시공휴일. 정부가 그 해에만 정하는 휴일이다. */
    public static final String SE_TEMPORARY = "02";
    /** 회사지정휴일. 창립기념일처럼 회사가 쉬기로 정한 날이다. */
    public static final String SE_COMPANY = "03";

    /** 공공데이터 API 로 받아 온 휴일. 동기화가 덮어쓸 수 있다. */
    public static final String SRC_API = "01";
    /** 사람이 화면에서 직접 넣은 휴일. 동기화가 건드리지 않는다. */
    public static final String SRC_MANUAL = "02";

    /** 휴일구분의 공통코드ID. */
    private static final String CODE_ID = "HLDY_SE";
    private static final Set<String> SE_CODES = Set.of(SE_STATUTORY, SE_TEMPORARY, SE_COMPANY);

    private HolidayCode() {
    }

    /** 화면에서 고를 수 있는 휴일구분인지. */
    public static boolean isValidSeCode(String seCode) {
        return seCode != null && SE_CODES.contains(seCode);
    }

    /** 휴일구분코드의 한글명. 모르는 코드면 코드값을 그대로 돌려준다. */
    public static String seName(String seCode) {
        return CodeNames.name(CODE_ID, seCode);
    }

    /** 출처구분코드의 한글명. 모르는 코드면 코드값을 그대로 돌려준다. */
    public static String srcName(String srcCode) {
        return CodeNames.name(CodeNames.SRC_SE, srcCode);
    }

    /** 고를 수 있는 휴일구분 목록 (코드 → 한글명). */
    public static Map<String, String> seCodes() {
        return CodeNames.of(CODE_ID);
    }
}
