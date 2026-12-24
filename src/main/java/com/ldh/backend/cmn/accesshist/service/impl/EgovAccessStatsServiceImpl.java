package com.ldh.backend.cmn.accesshist.service.impl;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.accesshist.dao.AccessStatsDAO;
import com.ldh.backend.cmn.accesshist.dto.AccessHistExcel;
import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;
import com.ldh.backend.cmn.accesshist.dto.AccessStatsResponse;
import com.ldh.backend.cmn.accesshist.dto.AccessStatsRow;
import com.ldh.backend.cmn.accesshist.dto.PageStatsRow;
import com.ldh.backend.cmn.accesshist.service.EgovAccessStatsService;
import com.ldh.backend.cmn.accesshist.util.AccessHistExcelColumns;
import com.ldh.backend.cmn.accesshist.util.AccessHistExcelWriter;
import com.ldh.backend.cmn.accesshist.util.AccessStatsUnit;
import com.ldh.backend.cmn.accesshist.vo.AccessStatsVO;
import com.ldh.backend.cmn.exception.BadRequestException;

/** 접속통계 비즈니스 로직. */
@Service("accessStatsService")
@Transactional(readOnly = true)
public class EgovAccessStatsServiceImpl extends EgovAbstractServiceImpl implements EgovAccessStatsService {

    private final AccessStatsDAO accessStatsDAO;

    public EgovAccessStatsServiceImpl(AccessStatsDAO accessStatsDAO) {
        this.accessStatsDAO = accessStatsDAO;
    }

    @Override
    public AccessStatsResponse selectLoginStats(AccessStatsUnit unit, AccessHistSearchRequest request) {
        List<AccessStatsRow> rows = selectLoginRows(unit, request);
        AccessStatsVO total = accessStatsDAO.selectLoginTotal(request.fromDt(), request.toDt());
        return new AccessStatsResponse(total.getSuccessCnt(), total.getFailCnt(), total.getUserCnt(), rows);
    }

    @Override
    public AccessHistExcel selectLoginStatsExcel(AccessStatsUnit unit, AccessHistSearchRequest request) {
        return AccessHistExcelWriter.write("기간별접속통계", AccessHistExcelColumns.LOGIN_STATS,
                selectLoginRows(unit, request));
    }

    @Override
    public List<PageStatsRow> selectPageStats(AccessHistSearchRequest request) {
        checkPeriod(request);
        return accessStatsDAO.selectPageStats(request.fromDt(), request.toDt()).stream()
                .map(PageStatsRow::from).toList();
    }

    @Override
    public AccessHistExcel selectPageStatsExcel(AccessHistSearchRequest request) {
        return AccessHistExcelWriter.write("화면별이용통계", AccessHistExcelColumns.PAGE_STATS,
                selectPageStats(request));
    }

    private List<AccessStatsRow> selectLoginRows(AccessStatsUnit unit, AccessHistSearchRequest request) {
        checkPeriod(request);
        List<String> labels = unit.labels(request.fromDe(), request.toDe());
        Map<String, AccessStatsRow> counted = accessStatsDAO
                .selectLoginStats(unit, request.fromDt(), request.toDt()).stream()
                .map(AccessStatsRow::from)
                .collect(Collectors.toMap(AccessStatsRow::label, row -> row));
        return labels.stream()
                .map(label -> counted.getOrDefault(label, new AccessStatsRow(label, 0, 0, 0)))
                .toList();
    }

    private static void checkPeriod(AccessHistSearchRequest request) {
        if (request.fromDe() == null || request.toDe() == null) {
            throw new BadRequestException("기간을 입력하세요.");
        }
        request.checkPeriod();
    }
}
