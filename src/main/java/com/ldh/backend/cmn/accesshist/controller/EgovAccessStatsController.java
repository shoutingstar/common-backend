package com.ldh.backend.cmn.accesshist.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;
import com.ldh.backend.cmn.accesshist.dto.AccessStatsResponse;
import com.ldh.backend.cmn.accesshist.dto.PageStatsRow;
import com.ldh.backend.cmn.accesshist.service.EgovAccessStatsService;
import com.ldh.backend.cmn.accesshist.util.AccessHistExcelFile;
import com.ldh.backend.cmn.accesshist.util.AccessStatsUnit;
import com.ldh.backend.cmn.workhist.annotation.WorkHist;
import com.ldh.backend.cmn.workhist.util.WorkHistCode;

/**
 * 접속통계 API. 경로 전체가 관리자 전용이라 WebMvcConfig 의 adminInterceptor 가 막는다.
 * 숫자만 내려 주고 누구인지는 담지 않아 개인정보 접속이력에 남기지 않는다.
 */
@RestController
@RequestMapping("/api/access-stats")
public class EgovAccessStatsController {

    /** 접속통계 화면 경로 (cmn_program.program_url). */
    private static final String PAGE_URL = "/system/access-stats";

    private final EgovAccessStatsService accessStatsService;

    public EgovAccessStatsController(EgovAccessStatsService accessStatsService) {
        this.accessStatsService = accessStatsService;
    }

    /** 기간별 접속 통계. */
    @GetMapping("/login")
    public AccessStatsResponse login(
            @RequestParam(defaultValue = "DAY") AccessStatsUnit unit,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDe,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDe) {
        return accessStatsService.selectLoginStats(unit, period(fromDe, toDe));
    }

    @GetMapping("/login/excel")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_HIST, type = WorkHistCode.TYPE_DOWNLOAD,
            work = "기간별 접속통계 다운로드")
    public ResponseEntity<byte[]> loginExcel(
            @RequestParam(defaultValue = "DAY") AccessStatsUnit unit,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDe,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDe) {
        AccessHistSearchRequest request = period(fromDe, toDe);
        return AccessHistExcelFile.of("기간별접속통계", request, accessStatsService.selectLoginStatsExcel(unit, request));
    }

    /** 화면별 이용 통계. */
    @GetMapping("/page")
    public List<PageStatsRow> page(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDe,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDe) {
        return accessStatsService.selectPageStats(period(fromDe, toDe));
    }

    @GetMapping("/page/excel")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_HIST, type = WorkHistCode.TYPE_DOWNLOAD,
            work = "화면별 이용통계 다운로드")
    public ResponseEntity<byte[]> pageExcel(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDe,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDe) {
        AccessHistSearchRequest request = period(fromDe, toDe);
        return AccessHistExcelFile.of("화면별이용통계", request, accessStatsService.selectPageStatsExcel(request));
    }

    private static AccessHistSearchRequest period(LocalDate fromDe, LocalDate toDe) {
        return new AccessHistSearchRequest(fromDe, toDe, null, null, null, null);
    }
}
