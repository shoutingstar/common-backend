package com.ldh.backend.cmn.accesshist.util;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.ldh.backend.cmn.accesshist.dto.AccessHistExcel;
import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;
import com.ldh.backend.cmn.workhist.util.WorkHistContext;

/** 이력 엑셀을 내려받는 응답. 무엇을 얼마나 내려받았는지도 이력에 알려 준다. */
public final class AccessHistExcelFile {

    /** 내려받는 파일 이름에 붙일 날짜. */
    private static final DateTimeFormatter FILE_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");

    private AccessHistExcelFile() {
    }

    public static ResponseEntity<byte[]> of(String title, AccessHistSearchRequest request, AccessHistExcel excel) {
        PrvcAccessContext.record(excel.rowCount(), excel.subjects());
        WorkHistContext.detail(period(request) + ", " + excel.rowCount() + "건");

        String fileName = title + "_" + LocalDate.now().format(FILE_DATE) + ".xlsx";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                // 한글 파일명이 깨지지 않도록 RFC 5987 형식(filename*)으로 함께 준다.
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(fileName, StandardCharsets.UTF_8).build().toString())
                .body(excel.content());
    }

    private static String period(AccessHistSearchRequest request) {
        if (request.fromDe() == null && request.toDe() == null) {
            return "전체 기간";
        }
        return (request.fromDe() == null ? "" : request.fromDe()) + " ~ "
                + (request.toDe() == null ? "" : request.toDe());
    }
}
