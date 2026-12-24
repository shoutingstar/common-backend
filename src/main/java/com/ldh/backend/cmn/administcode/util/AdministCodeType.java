package com.ldh.backend.cmn.administcode.util;

import java.util.Map;
import java.util.Set;

import com.ldh.backend.cmn.code.util.CodeNames;

/**
 * 행정코드 구분값.
 * 코드값의 뜻은 여기서 정하고, 이름은 공통코드(cmn_code_detail)에서 읽는다.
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

    /** 행정구역구분의 공통코드ID. */
    private static final String CODE_ID = "ZONE_SE";
    private static final Set<String> SE_CODES = Set.of(SE_LEGAL, SE_ADMINIST);

    private AdministCodeType() {
    }

    /** 구역구분 목록 (코드 → 한글명). */
    public static Map<String, String> seCodes() {
        return CodeNames.of(CODE_ID);
    }

    public static boolean isValidSe(String zoneSeCd) {
        return zoneSeCd != null && SE_CODES.contains(zoneSeCd);
    }

    /** 모르는 코드면 코드값을 그대로 돌려준다. */
    public static String seName(String zoneSeCd) {
        return CodeNames.name(CODE_ID, zoneSeCd);
    }

    /** 모르는 코드면 코드값을 그대로 돌려준다. */
    public static String srcName(String srcSeCd) {
        return CodeNames.name(CodeNames.SRC_SE, srcSeCd);
    }
}
