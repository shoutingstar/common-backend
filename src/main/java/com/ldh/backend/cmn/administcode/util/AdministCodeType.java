package com.ldh.backend.cmn.administcode.util;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 행정코드 구분값.
 * 공통코드 테이블이 생기면 그때 옮긴다. 지금은 이 한 곳에만 둔다.
 */
public final class AdministCodeType {

    /** 구역구분: 법정동. 법으로 정한 동으로, 주소와 등기에 쓴다. */
    public static final String SE_LEGAL = "01";
    /** 구역구분: 행정동. 주민센터 관할 단위다. */
    public static final String SE_ADMINIST = "02";

    /** 출처구분: 공공데이터 API */
    public static final String SRC_API = "01";
    /** 출처구분: 직접등록 */
    public static final String SRC_MANUAL = "02";

    private static final Map<String, String> SE_NAMES = new LinkedHashMap<>();
    private static final Map<String, String> SRC_NAMES = Map.of(SRC_API, "공공데이터", SRC_MANUAL, "직접등록");

    static {
        SE_NAMES.put(SE_LEGAL, "법정동");
        SE_NAMES.put(SE_ADMINIST, "행정동");
    }

    private AdministCodeType() {
    }

    /** 구역구분 목록 (코드 → 한글명). */
    public static Map<String, String> seCodes() {
        return Collections.unmodifiableMap(SE_NAMES);
    }

    public static boolean isValidSe(String zoneSeCd) {
        return zoneSeCd != null && SE_NAMES.containsKey(zoneSeCd);
    }

    /** 모르는 코드면 코드값을 그대로 돌려준다. */
    public static String seName(String zoneSeCd) {
        return SE_NAMES.getOrDefault(zoneSeCd, zoneSeCd);
    }

    /** 모르는 코드면 코드값을 그대로 돌려준다. */
    public static String srcName(String srcSeCd) {
        return SRC_NAMES.getOrDefault(srcSeCd, srcSeCd);
    }
}
