package com.ldh.backend.cmn.accesshist.service;

import java.util.List;

import com.ldh.backend.cmn.accesshist.dto.AccessHistExcel;
import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;
import com.ldh.backend.cmn.accesshist.dto.AccessStatsResponse;
import com.ldh.backend.cmn.accesshist.dto.PageStatsRow;
import com.ldh.backend.cmn.accesshist.util.AccessStatsUnit;

/** 접속통계 서비스. 조건에서 기간만 쓰고, 시작일과 종료일은 꼭 있어야 한다. */
public interface EgovAccessStatsService {

    /** 기간별 접속. 기록이 없는 구간도 0 으로 넣는다. */
    AccessStatsResponse selectLoginStats(AccessStatsUnit unit, AccessHistSearchRequest request);

    AccessHistExcel selectLoginStatsExcel(AccessStatsUnit unit, AccessHistSearchRequest request);

    /** 화면별 이용. 한 번도 열지 않은 화면은 나오지 않는다. */
    List<PageStatsRow> selectPageStats(AccessHistSearchRequest request);

    AccessHistExcel selectPageStatsExcel(AccessHistSearchRequest request);
}
