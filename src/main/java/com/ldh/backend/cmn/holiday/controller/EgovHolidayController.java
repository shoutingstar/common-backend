package com.ldh.backend.cmn.holiday.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ldh.backend.cmn.holiday.dto.HolidayRequest;
import com.ldh.backend.cmn.holiday.dto.HolidayResponse;
import com.ldh.backend.cmn.holiday.dto.HolidaySyncResponse;
import com.ldh.backend.cmn.holiday.service.EgovHolidayService;
import com.ldh.backend.cmn.holiday.util.HolidayCode;
import com.ldh.backend.cmn.interceptor.AuthInterceptor;
import com.ldh.backend.cmn.workhist.annotation.WorkHist;
import com.ldh.backend.cmn.workhist.util.WorkHistCode;

import jakarta.validation.Valid;

/**
 * 공휴일 API.
 *
 * 조회(GET)는 로그인한 사용자 누구나 할 수 있다. 달력에 쉬는 날을 칠하기 위해서다.
 * 나머지는 관리자만 쓸 수 있고, 그 확인은 서비스에서 한다.
 * 같은 경로를 메서드별로 가려야 해서 AdminInterceptor 로는 막을 수 없기 때문이다.
 */
@RestController
@RequestMapping("/api/holidays")
public class EgovHolidayController {

    /** 공휴일관리 화면 경로 (cmn_program.program_url). 업무 이력에 메뉴 이름으로 남는다. */
    private static final String PAGE_URL = "/system/holiday";

    private final EgovHolidayService holidayService;

    public EgovHolidayController(EgovHolidayService holidayService) {
        this.holidayService = holidayService;
    }

    /** 달력용. 기간 안의 쉬는 날. */
    @GetMapping
    public List<HolidayResponse> holidays(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return holidayService.selectHolidays(from, to);
    }

    /** 관리 화면용. 꺼 둔 휴일까지 포함한다. */
    @GetMapping("/manage")
    public List<HolidayResponse> holidaysForManage(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return holidayService.selectHolidaysForManage(userId, from, to);
    }

    /** 화면의 휴일구분 선택상자에 쓸 코드 목록과, 동기화를 쓸 수 있는지 여부. */
    @GetMapping("/codes")
    public Map<String, Object> codes() {
        return Map.of(
                "seCodes", HolidayCode.seCodes(),
                "syncAvailable", holidayService.isSyncAvailable());
    }

    @GetMapping("/{hldyId}")
    public HolidayResponse holiday(@PathVariable Long hldyId) {
        return holidayService.selectHoliday(hldyId);
    }

    @PostMapping
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_HOLIDAY, type = WorkHistCode.TYPE_CREATE,
            work = "공휴일 등록")
    public ResponseEntity<HolidayResponse> create(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @Valid @RequestBody HolidayRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(holidayService.insertHoliday(userId, request));
    }

    @PutMapping("/{hldyId}")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_HOLIDAY, type = WorkHistCode.TYPE_UPDATE,
            work = "공휴일 수정")
    public HolidayResponse update(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @PathVariable Long hldyId,
            @Valid @RequestBody HolidayRequest request) {
        return holidayService.updateHoliday(userId, hldyId, request);
    }

    @DeleteMapping("/{hldyId}")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_HOLIDAY, type = WorkHistCode.TYPE_DELETE,
            work = "공휴일 삭제")
    public ResponseEntity<Void> delete(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @PathVariable Long hldyId) {
        holidayService.deleteHoliday(userId, hldyId);
        return ResponseEntity.noContent().build();
    }

    /** 공공데이터에서 그 해 법정공휴일을 받아 와 없는 것만 넣는다. */
    @PostMapping("/sync")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_HOLIDAY, type = WorkHistCode.TYPE_CREATE,
            work = "공휴일 동기화")
    public HolidaySyncResponse sync(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @RequestParam int year) {
        return holidayService.syncHolidays(userId, year);
    }
}
