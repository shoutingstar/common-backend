package com.ldh.backend.cmn.code.util;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.ldh.backend.cmn.code.vo.CodeDetailVO;

/**
 * 공통코드의 이름을 담아 두는 자리.
 *
 * 목록 한 줄마다 이름을 찾으므로 그때그때 DB 를 읽지 않는다.
 * 서버가 뜰 때와 공통코드를 고쳤을 때 EgovCodeServiceImpl 이 통째로 갈아 끼운다.
 * 코드값의 뜻(어떤 값이 '정상'인지)은 각 기능의 코드 클래스가 갖고, 여기에는 이름만 둔다.
 */
public final class CodeNames {

    /** 출처구분 (01 공공데이터, 02 직접등록). 공휴일과 행정코드가 함께 쓴다. */
    public static final String SRC_SE = "SRC_SE";
    /** 처리결과 (S 성공, F 실패). 이력들이 함께 쓴다. */
    public static final String RSLT = "RSLT";

    /** 코드ID → (상세코드 → 이름). 정렬순서를 지킨다. */
    private static volatile Map<String, Map<String, String>> names = Map.of();

    private CodeNames() {
    }

    /** 정렬된 상세코드 전체로 갈아 끼운다. */
    public static void replaceAll(List<CodeDetailVO> details) {
        Map<String, Map<String, String>> loaded = new LinkedHashMap<>();
        details.forEach(detail -> loaded.computeIfAbsent(detail.getCodeId(), id -> new LinkedHashMap<>())
                .put(detail.getDtlCd(), detail.getDtlNm()));
        loaded.replaceAll((codeId, byCode) -> Collections.unmodifiableMap(byCode));
        names = loaded;
    }

    /** 상세코드의 이름. 모르는 코드면 코드값을 그대로 돌려준다. */
    public static String name(String codeId, String dtlCd) {
        return of(codeId).getOrDefault(dtlCd, dtlCd);
    }

    /** 상세코드 → 이름. 정렬순서대로다. */
    public static Map<String, String> of(String codeId) {
        return names.getOrDefault(codeId, Collections.emptyMap());
    }
}
