package com.ldh.backend.cmn.accesshist.dto;

import java.util.List;

import com.ldh.backend.cmn.accesshist.vo.AccessStatsVO;

/**
 * 구간 하나의 로그인 통계.
 *
 * @param label   구간 이름 ('2026-12-24', '2026-12', '09시')
 * @param userCnt 로그인에 성공한 서로 다른 사용자 수
 */
public record AccessStatsRow(String label, long successCnt, long failCnt, long userCnt) implements PrvcSubjectRow {

    public static AccessStatsRow from(AccessStatsVO vo) {
        return new AccessStatsRow(vo.getLabel(), vo.getSuccessCnt(), vo.getFailCnt(), vo.getUserCnt());
    }

    /** 숫자만 있고 누구인지는 담기지 않는다. */
    @Override
    public List<String> prvcSubjects() {
        return List.of();
    }
}
