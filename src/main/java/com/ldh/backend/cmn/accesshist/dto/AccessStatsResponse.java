package com.ldh.backend.cmn.accesshist.dto;

import java.util.List;

/**
 * 기간별 접속통계.
 *
 * @param userCnt 기간 전체의 접속자 수. 구간마다 겹치는 사람이 있어 rows 의 합과 다르다.
 */
public record AccessStatsResponse(long successCnt, long failCnt, long userCnt, List<AccessStatsRow> rows) {
}
