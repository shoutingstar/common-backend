package com.ldh.backend.cmn.accesshist.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.OffsetDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.accesshist.dto.AccessHistExcel;
import com.ldh.backend.cmn.accesshist.dto.PrvcSubjectRow;

/**
 * 이력 목록을 엑셀(.xlsx) 로 만든다. 맨 앞에 순번을 붙인다.
 *
 * 건수가 많아질 수 있어 SXSSF(스트리밍) 로 쓴다. 메모리에 100 줄만 들고 나머지는 임시파일로 흘린다.
 * 다 쓰고 나면 dispose() 로 임시파일을 꼭 지운다.
 */
public final class AccessHistExcelWriter {

    /**
     * 엑셀 한 번에 담을 수 있는 최대 건수.
     * 넘으면 조용히 자르지 않고 기간을 좁혀 달라고 알린다. 잘린 줄 모르는 쪽이 더 위험하다.
     */
    private static final int MAX_ROWS = 100_000;

    /** 메모리에 들고 있을 줄 수. 넘으면 임시파일로 내려간다. */
    private static final int WINDOW_SIZE = 100;

    private AccessHistExcelWriter() {
    }

    /** 한 번에 담을 수 있는 건수인지 본다. 목록을 읽기 전에 부른다. */
    public static void checkRowCount(long totalCount) {
        if (totalCount > MAX_ROWS) {
            throw new BadRequestException(
                    "내려받을 건수가 너무 많습니다 (" + totalCount + "건). 기간을 좁혀 주세요. "
                            + "한 번에 " + MAX_ROWS + "건까지 받을 수 있습니다.");
        }
    }

    /** 목록을 .xlsx 로 만든다. 묶음 이름이 있는 열이 하나라도 있으면 머리글이 두 줄이 된다. */
    public static <T extends PrvcSubjectRow> AccessHistExcel write(String sheetName, List<AccessHistExcelColumn<T>> columns,
            List<T> rows) {
        SXSSFWorkbook workbook = new SXSSFWorkbook(WINDOW_SIZE);
        try {
            workbook.setCompressTempFiles(true);
            Sheet sheet = workbook.createSheet(sheetName);
            CellStyle dateStyle = dateStyle(workbook);

            int rowNum = writeHeader(sheet, columns, headerStyle(workbook));
            Set<String> subjects = new LinkedHashSet<>();
            int seq = 1;
            for (T item : rows) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(seq++);
                subjects.addAll(item.prvcSubjects());
                for (int i = 0; i < columns.size(); i++) {
                    setValue(row.createCell(i + 1), columns.get(i).value().apply(item), dateStyle);
                }
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return new AccessHistExcel(out.toByteArray(), rows.size(), subjects);
        } catch (IOException e) {
            throw new UncheckedIOException("이력 엑셀을 만들지 못했습니다.", e);
        } finally {
            // 임시파일을 지운 뒤에 닫는다. 순서가 바뀌면 파일이 남는다.
            workbook.dispose();
            closeQuietly(workbook);
        }
    }

    /** 머리글을 쓰고 다음에 쓸 줄 번호를 돌려준다. */
    private static <T> int writeHeader(Sheet sheet, List<AccessHistExcelColumn<T>> columns, CellStyle style) {
        boolean grouped = columns.stream().anyMatch(c -> c.group() != null);
        // SXSSF 는 autoSizeColumn 을 쓸 수 없다(줄이 메모리에 없다). 너비를 직접 준다.
        sheet.setColumnWidth(0, 8 * 256);
        for (int i = 0; i < columns.size(); i++) {
            sheet.setColumnWidth(i + 1, columns.get(i).width() * 256);
        }

        if (!grouped) {
            Row header = sheet.createRow(0);
            headerCell(header, 0, "순번", style);
            for (int i = 0; i < columns.size(); i++) {
                headerCell(header, i + 1, columns.get(i).header(), style);
            }
            return 1;
        }

        Row groupRow = sheet.createRow(0);
        Row header = sheet.createRow(1);
        headerCell(groupRow, 0, "순번", style);
        headerCell(header, 0, "", style);
        sheet.addMergedRegion(new CellRangeAddress(0, 1, 0, 0));

        int groupStart = 0;
        for (int i = 0; i < columns.size(); i++) {
            headerCell(groupRow, i + 1, columns.get(i).group(), style);
            headerCell(header, i + 1, columns.get(i).header(), style);

            boolean lastOfGroup = i == columns.size() - 1
                    || !Objects.equals(columns.get(i).group(), columns.get(i + 1).group());
            if (lastOfGroup) {
                if (i > groupStart) {
                    sheet.addMergedRegion(new CellRangeAddress(0, 0, groupStart + 1, i + 1));
                }
                groupStart = i + 1;
            }
        }
        return 2;
    }

    private static void headerCell(Row row, int index, String text, CellStyle style) {
        Cell cell = row.createCell(index);
        cell.setCellValue(text);
        cell.setCellStyle(style);
    }

    private static void setValue(Cell cell, Object value, CellStyle dateStyle) {
        if (value instanceof OffsetDateTime dateTime) {
            // 엑셀에는 시간대 개념이 없다. 서버가 쓰는 시간대의 벽시계 값으로 적는다.
            cell.setCellValue(dateTime.toLocalDateTime());
            cell.setCellStyle(dateStyle);
        } else if (value instanceof Number number) {
            cell.setCellValue(number.doubleValue());
        } else if (value != null) {
            cell.setCellValue(value.toString());
        }
    }

    private static CellStyle headerStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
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
