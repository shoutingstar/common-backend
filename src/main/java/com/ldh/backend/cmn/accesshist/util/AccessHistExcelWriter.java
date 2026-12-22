package com.ldh.backend.cmn.accesshist.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.OffsetDateTime;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import com.ldh.backend.cmn.accesshist.dto.AccessHistResponse;

/**
 * 접속이력 목록을 엑셀(.xlsx) 로 만든다.
 *
 * 건수가 많아질 수 있어 SXSSF(스트리밍) 로 쓴다. 메모리에 100 줄만 들고 나머지는 임시파일로 흘린다.
 * 다 쓰고 나면 dispose() 로 임시파일을 꼭 지운다.
 */
public final class AccessHistExcelWriter {

    /** 메모리에 들고 있을 줄 수. 넘으면 임시파일로 내려간다. */
    private static final int WINDOW_SIZE = 100;

    private static final String[] HEADERS = {
            "로그인 일시", "로그아웃 일시", "계정권한", "아이디", "이름",
            "부서명", "접속지 IP", "로그인 결과", "실패사유"
    };

    /** 헤더 차례와 맞춘 열 너비(글자 수 기준). */
    private static final int[] WIDTHS = { 20, 20, 12, 16, 12, 16, 18, 12, 30 };

    private AccessHistExcelWriter() {
    }

    /** 목록을 .xlsx 바이트로 만든다. */
    public static byte[] write(List<AccessHistResponse> rows) {
        SXSSFWorkbook workbook = new SXSSFWorkbook(WINDOW_SIZE);
        try {
            workbook.setCompressTempFiles(true);
            Sheet sheet = workbook.createSheet("접속이력");

            CellStyle headerStyle = headerStyle(workbook);
            CellStyle dateStyle = dateStyle(workbook);

            writeHeader(sheet, headerStyle);

            int rowNum = 1;
            for (AccessHistResponse hist : rows) {
                writeRow(sheet.createRow(rowNum++), hist, dateStyle);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("접속이력 엑셀을 만들지 못했습니다.", e);
        } finally {
            // 임시파일을 지운 뒤에 닫는다. 순서가 바뀌면 파일이 남는다.
            workbook.dispose();
            closeQuietly(workbook);
        }
    }

    private static void writeHeader(Sheet sheet, CellStyle style) {
        Row header = sheet.createRow(0);
        for (int i = 0; i < HEADERS.length; i++) {
            Cell cell = header.createCell(i);
            cell.setCellValue(HEADERS[i]);
            cell.setCellStyle(style);
            // SXSSF 는 autoSizeColumn 을 쓸 수 없다(줄이 메모리에 없다). 너비를 직접 준다.
            sheet.setColumnWidth(i, WIDTHS[i] * 256);
        }
    }

    private static void writeRow(Row row, AccessHistResponse hist, CellStyle dateStyle) {
        setDate(row.createCell(0), hist.loginDt(), dateStyle);
        setDate(row.createCell(1), hist.logoutDt(), dateStyle);
        // 권한명이 비어 있으면 코드라도 보여 준다. 빈칸보다는 낫다.
        row.createCell(2).setCellValue(blankToEmpty(
                hist.authNm() != null && !hist.authNm().isBlank() ? hist.authNm() : hist.authCd()));
        row.createCell(3).setCellValue(blankToEmpty(hist.loginId()));
        row.createCell(4).setCellValue(blankToEmpty(hist.userNm()));
        row.createCell(5).setCellValue(blankToEmpty(hist.deptNm()));
        row.createCell(6).setCellValue(blankToEmpty(hist.accessIp()));
        row.createCell(7).setCellValue(blankToEmpty(hist.loginRsltNm()));
        row.createCell(8).setCellValue(blankToEmpty(hist.failRsn()));
    }

    private static void setDate(Cell cell, OffsetDateTime value, CellStyle style) {
        if (value == null) {
            return;
        }
        // 엑셀에는 시간대 개념이 없다. 서버가 쓰는 시간대의 벽시계 값으로 적는다.
        cell.setCellValue(value.toLocalDateTime());
        cell.setCellStyle(style);
    }

    private static String blankToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static CellStyle headerStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    private static CellStyle dateStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setDataFormat(workbook.createDataFormat().getFormat("yyyy-mm-dd hh:mm:ss"));
        return style;
    }

    private static void closeQuietly(SXSSFWorkbook workbook) {
        try {
            workbook.close();
        } catch (IOException ignored) {
            // 이미 만든 바이트는 돌려줄 수 있다. 닫다가 난 오류로 다운로드를 막지 않는다.
        }
    }
}
