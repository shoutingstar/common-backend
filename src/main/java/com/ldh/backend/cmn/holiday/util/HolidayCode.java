package com.ldh.backend.cmn.holiday.util;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 휴일구분코드와 출처구분코드.
 *
 * 전자정부 표준프레임워크 공통컴포넌트는 휴일구분을 공통코드 COM017
 * (01 법정휴일 / 02 법정공휴일 / 03 임시공휴일)로 관리한다.
 * 이 저장소에는 아직 공통코드 테이블이 없어 코드값을 여기 한 곳에 모았다.
 * 공통코드 기능을 만들게 되면 이 클래스를 그 테이블로 옮긴다.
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

    private static final Map<String, String> SE_NAMES = new LinkedHashMap<>();
    private static final Map<String, String> SRC_NAMES = new LinkedHashMap<>();

    static {
        SE_NAMES.put(SE_STATUTORY, "법정공휴일");
        SE_NAMES.put(SE_TEMPORARY, "임시공휴일");
        SE_NAMES.put(SE_COMPANY, "회사지정휴일");

        SRC_NAMES.put(SRC_API, "공공데이터");
        SRC_NAMES.put(SRC_MANUAL, "직접등록");
    }

    private HolidayCode() {
    }

    /** 화면에서 고를 수 있는 휴일구분인지. */
    public static boolean isValidSeCode(String seCode) {
        return SE_NAMES.containsKey(seCode);
    }

    /** 휴일구분코드의 한글명. 모르는 코드면 코드값을 그대로 돌려준다. */
    public static String seName(String seCode) {
        return SE_NAMES.getOrDefault(seCode, seCode);
    }

    /** 출처구분코드의 한글명. 모르는 코드면 코드값을 그대로 돌려준다. */
    public static String srcName(String srcCode) {
        return SRC_NAMES.getOrDefault(srcCode, srcCode);
    }

    /** 고를 수 있는 휴일구분 목록 (코드 → 한글명). */
    public static Map<String, String> seCodes() {
        return Map.copyOf(SE_NAMES);
    }
}
