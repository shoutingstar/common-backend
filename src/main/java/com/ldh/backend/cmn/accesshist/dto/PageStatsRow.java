package com.ldh.backend.cmn.accesshist.dto;

import java.util.List;

import com.ldh.backend.cmn.accesshist.vo.PageStatsVO;

/**
 * 화면 하나의 이용 통계.
 *
 * @param pageNm    가장 최근에 열었을 때의 이름
 * @param accessCnt 화면을 연 횟수
 * @param userCnt   화면을 연 서로 다른 사용자 수
 * @param denyCnt   권한이 없어 막힌 횟수. accessCnt 에 들어가지 않는다.
 */
public record PageStatsRow(String pageUrl, String pageNm, String menuNm, long accessCnt, long userCnt, long denyCnt)
        implements PrvcSubjectRow {

    public static PageStatsRow from(PageStatsVO vo) {
        return new PageStatsRow(vo.getPageUrl(), vo.getPageNm(), vo.getMenuNm(),
                vo.getAccessCnt(), vo.getUserCnt(), vo.getDenyCnt());
    }

    /** 숫자만 있고 누구인지는 담기지 않는다. */
    @Override
    public List<String> prvcSubjects() {
        return List.of();
    }
}
