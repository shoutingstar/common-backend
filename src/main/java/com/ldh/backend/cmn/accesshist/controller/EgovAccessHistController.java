package com.ldh.backend.cmn.accesshist.controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;
import com.ldh.backend.cmn.accesshist.service.EgovAccessHistService;

/**
 * 사용자 접속 이력 조회 API.
 * 경로 전체가 관리자 전용이라 WebMvcConfig 의 adminInterceptor 가 막는다.
 */
@RestController
@RequestMapping("/api/access-hist")
public class EgovAccessHistController {

    /** 내려받는 파일 이름에 붙일 날짜. */
    private static final DateTimeFormatter FILE_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final EgovAccessHistService accessHistService;

    public EgovAccessHistController(EgovAccessHistService accessHistService) {
        this.accessHistService = accessHistService;
    }

    /** 조건에 맞는 접속 이력 목록 (한 쪽씩). */
    @GetMapping
    public AccessHistPageResponse list(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDe,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDe,
            @RequestParam(required = false) String authCd,
            @RequestParam(required = false) String loginRslt,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return accessHistService.selectAccessHistList(
                new AccessHistSearchRequest(fromDe, toDe, authCd, loginRslt, page, size));
    }

    /**
     * 조건에 맞는 접속 이력 전체를 엑셀(.xlsx) 로 내려받는다.
     * 화면에 보이는 쪽이 아니라 조건에 맞는 전부가 담긴다.
     */
    @GetMapping("/excel")
    public ResponseEntity<byte[]> excel(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDe,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDe,
            @RequestParam(required = false) String authCd,
            @RequestParam(required = false) String loginRslt) {
        byte[] body = accessHistService.selectAccessHistExcel(
                new AccessHistSearchRequest(fromDe, toDe, authCd, loginRslt, null, null));

        String fileName = "접속이력_" + LocalDate.now().format(FILE_DATE) + ".xlsx";

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                // 한글 파일명이 깨지지 않도록 RFC 5987 형식(filename*)으로 함께 준다.
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        org.springframework.http.ContentDisposition.attachment()
                                .filename(fileName, java.nio.charset.StandardCharsets.UTF_8)
                                .build().toString())
                .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(body.length))
                .body(body);
    }
}
