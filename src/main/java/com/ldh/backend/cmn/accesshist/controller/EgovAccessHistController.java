package com.ldh.backend.cmn.accesshist.controller;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ldh.backend.cmn.accesshist.annotation.PrvcAccess;
import com.ldh.backend.cmn.accesshist.dto.AccessHistExcel;
import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.accesshist.dto.AccessHistResponse;
import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;
import com.ldh.backend.cmn.accesshist.dto.PageAccessHistResponse;
import com.ldh.backend.cmn.accesshist.dto.PrvcAccessHistResponse;
import com.ldh.backend.cmn.accesshist.dto.PrvcSubjectRow;
import com.ldh.backend.cmn.accesshist.service.EgovAccessHistService;
import com.ldh.backend.cmn.accesshist.service.EgovPageAccessHistService;
import com.ldh.backend.cmn.accesshist.service.EgovPrvcAccessHistService;
import com.ldh.backend.cmn.accesshist.util.AccessHistCode;
import com.ldh.backend.cmn.accesshist.util.PrvcAccessContext;

/**
 * 접속이력 조회 API (로그인 / 페이지 / 개인정보).
 * 경로 전체가 관리자 전용이라 WebMvcConfig 의 adminInterceptor 가 막는다.
 *
 * 이력에도 이름·아이디·IP 가 들어 있어 조회와 다운로드 모두 개인정보 접속이력에 남긴다.
 */
@RestController
@RequestMapping("/api/access-hist")
public class EgovAccessHistController {

    /** 접속이력조회 화면 경로 (cmn_program.program_url). */
    private static final String PAGE_URL = "/system/access-hist";

    /** 내려받는 파일 이름에 붙일 날짜. */
    private static final DateTimeFormatter FILE_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final EgovAccessHistService accessHistService;
    private final EgovPageAccessHistService pageAccessHistService;
    private final EgovPrvcAccessHistService prvcAccessHistService;

    public EgovAccessHistController(EgovAccessHistService accessHistService,
            EgovPageAccessHistService pageAccessHistService,
            EgovPrvcAccessHistService prvcAccessHistService) {
        this.accessHistService = accessHistService;
        this.pageAccessHistService = pageAccessHistService;
        this.prvcAccessHistService = prvcAccessHistService;
    }

    /** 로그인 이력 목록 (한 쪽씩). */
    @GetMapping
    @PrvcAccess(pageUrl = PAGE_URL, type = AccessHistCode.PRCS_READ)
    public AccessHistPageResponse<AccessHistResponse> loginList(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDe,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDe,
            @RequestParam(required = false) String authCd,
            @RequestParam(required = false) String rslt,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return counted(accessHistService.selectAccessHistList(
                new AccessHistSearchRequest(fromDe, toDe, authCd, rslt, page, size)));
    }

    /** 로그인 이력 엑셀. 화면에 보이는 쪽이 아니라 조건에 맞는 전부가 담긴다. */
    @GetMapping("/excel")
    @PrvcAccess(pageUrl = PAGE_URL, type = AccessHistCode.PRCS_DOWNLOAD)
    public ResponseEntity<byte[]> loginExcel(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDe,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDe,
            @RequestParam(required = false) String authCd,
            @RequestParam(required = false) String rslt) {
        return excelFile("로그인이력", accessHistService.selectAccessHistExcel(
                new AccessHistSearchRequest(fromDe, toDe, authCd, rslt, null, null)));
    }

    /** 페이지 접속이력 목록 (한 쪽씩). */
    @GetMapping("/page")
    @PrvcAccess(pageUrl = PAGE_URL, type = AccessHistCode.PRCS_READ)
    public AccessHistPageResponse<PageAccessHistResponse> pageList(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDe,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDe,
            @RequestParam(required = false) String authCd,
            @RequestParam(required = false) String rslt,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return counted(pageAccessHistService.selectPageAccessHistList(
                new AccessHistSearchRequest(fromDe, toDe, authCd, rslt, page, size)));
    }

    /** 페이지 접속이력 엑셀. 화면에 보이는 쪽이 아니라 조건에 맞는 전부가 담긴다. */
    @GetMapping("/page/excel")
    @PrvcAccess(pageUrl = PAGE_URL, type = AccessHistCode.PRCS_DOWNLOAD)
    public ResponseEntity<byte[]> pageExcel(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDe,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDe,
            @RequestParam(required = false) String authCd,
            @RequestParam(required = false) String rslt) {
        return excelFile("페이지접속이력", pageAccessHistService.selectPageAccessHistExcel(
                new AccessHistSearchRequest(fromDe, toDe, authCd, rslt, null, null)));
    }

    /** 개인정보 접속이력 목록 (한 쪽씩). */
    @GetMapping("/prvc")
    @PrvcAccess(pageUrl = PAGE_URL, type = AccessHistCode.PRCS_READ)
    public AccessHistPageResponse<PrvcAccessHistResponse> prvcList(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDe,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDe,
            @RequestParam(required = false) String authCd,
            @RequestParam(required = false) String rslt,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return counted(prvcAccessHistService.selectPrvcAccessHistList(
                new AccessHistSearchRequest(fromDe, toDe, authCd, rslt, page, size)));
    }

    /** 개인정보 접속이력 엑셀. 화면에 보이는 쪽이 아니라 조건에 맞는 전부가 담긴다. */
    @GetMapping("/prvc/excel")
    @PrvcAccess(pageUrl = PAGE_URL, type = AccessHistCode.PRCS_DOWNLOAD)
    public ResponseEntity<byte[]> prvcExcel(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDe,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDe,
            @RequestParam(required = false) String authCd,
            @RequestParam(required = false) String rslt) {
        return excelFile("개인정보접속이력", prvcAccessHistService.selectPrvcAccessHistExcel(
                new AccessHistSearchRequest(fromDe, toDe, authCd, rslt, null, null)));
    }

    /** 화면에 실제로 내려간 줄만 처리건수와 대상자로 남긴다. 조건에 맞는 전체가 아니다. */
    private static <T extends PrvcSubjectRow> AccessHistPageResponse<T> counted(
            AccessHistPageResponse<T> response) {
        PrvcAccessContext.record(response.content().size(),
                response.content().stream().flatMap(row -> row.prvcSubjects().stream()).toList());
        return response;
    }

    private static ResponseEntity<byte[]> excelFile(String title, AccessHistExcel excel) {
        PrvcAccessContext.record(excel.rowCount(), excel.subjects());

        String fileName = title + "_" + LocalDate.now().format(FILE_DATE) + ".xlsx";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                // 한글 파일명이 깨지지 않도록 RFC 5987 형식(filename*)으로 함께 준다.
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(fileName, StandardCharsets.UTF_8).build().toString())
                .body(excel.content());
    }
}
