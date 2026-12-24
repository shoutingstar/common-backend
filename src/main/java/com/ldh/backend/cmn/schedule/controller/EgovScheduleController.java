package com.ldh.backend.cmn.schedule.controller;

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

import com.ldh.backend.cmn.interceptor.AuthInterceptor;
import com.ldh.backend.cmn.schedule.dto.ScheduleRequest;
import com.ldh.backend.cmn.schedule.dto.ScheduleResponse;
import com.ldh.backend.cmn.schedule.service.EgovScheduleService;
import com.ldh.backend.cmn.schedule.util.ScheduleCode;
import com.ldh.backend.cmn.workhist.annotation.WorkHist;
import com.ldh.backend.cmn.workhist.util.WorkHistCode;

import jakarta.validation.Valid;

/**
 * 일정 API. 로그인한 사용자라면 누구나 쓸 수 있다.
 * 누구 일정인지는 경로가 아니라 토큰에서 꺼낸 사용자 번호가 정한다.
 */
@RestController
@RequestMapping("/api/schedules")
public class EgovScheduleController {

    /** 일정관리 화면 경로 (cmn_program.program_url). 업무 이력에 메뉴 이름으로 남는다. */
    private static final String PAGE_URL = "/schedule";

    private final EgovScheduleService scheduleService;

    public EgovScheduleController(EgovScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    /** 달력용. 기간에 걸쳐 있는 내 개인일정과 전사공용일정. */
    @GetMapping
    public List<ScheduleResponse> schedules(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return scheduleService.selectSchedules(userId, from, to);
    }

    /** 화면의 일정구분 선택상자에 쓸 코드 목록. */
    @GetMapping("/codes")
    public Map<String, Object> codes() {
        return Map.of("seCodes", ScheduleCode.seCodes());
    }

    @GetMapping("/{schdlId}")
    public ScheduleResponse schedule(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @PathVariable Long schdlId) {
        return scheduleService.selectSchedule(userId, schdlId);
    }

    @PostMapping
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_SCHEDULE, type = WorkHistCode.TYPE_CREATE,
            work = "일정 등록")
    public ResponseEntity<ScheduleResponse> create(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @Valid @RequestBody ScheduleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(scheduleService.insertSchedule(userId, request));
    }

    @PutMapping("/{schdlId}")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_SCHEDULE, type = WorkHistCode.TYPE_UPDATE,
            work = "일정 수정")
    public ScheduleResponse update(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @PathVariable Long schdlId,
            @Valid @RequestBody ScheduleRequest request) {
        return scheduleService.updateSchedule(userId, schdlId, request);
    }

    @DeleteMapping("/{schdlId}")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_SCHEDULE, type = WorkHistCode.TYPE_DELETE,
            work = "일정 삭제")
    public ResponseEntity<Void> delete(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @PathVariable Long schdlId) {
        scheduleService.deleteSchedule(userId, schdlId);
        return ResponseEntity.noContent().build();
    }
}
