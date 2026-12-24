package com.ldh.backend.cmn.workhist.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ldh.backend.cmn.accesshist.annotation.PrvcAccess;
import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;
import com.ldh.backend.cmn.accesshist.util.AccessHistCode;
import com.ldh.backend.cmn.accesshist.util.AccessHistExcelFile;
import com.ldh.backend.cmn.accesshist.util.PrvcAccessContext;
import com.ldh.backend.cmn.workhist.annotation.WorkHist;
import com.ldh.backend.cmn.workhist.dto.AdminWorkHistResponse;
import com.ldh.backend.cmn.workhist.dto.UserWorkHistResponse;
import com.ldh.backend.cmn.workhist.service.EgovWorkHistService;
import com.ldh.backend.cmn.workhist.util.WorkHistCode;

/**
 * 사용자활동이력 조회 API (사용자 업무 / 관리자 업무).
 * 경로 전체가 관리자 전용이라 WebMvcConfig 의 adminInterceptor 가 막는다.
 *
 * 이력에도 이름·아이디·IP 가 들어 있어 조회와 다운로드 모두 개인정보 접속이력에 남긴다.
 */
@RestController
@RequestMapping("/api/work-hist")
public class EgovWorkHistController {

    /** 사용자활동이력 화면 경로 (cmn_program.program_url). */
    private static final String PAGE_URL = "/system/work-hist";

    private final EgovWorkHistService workHistService;

    public EgovWorkHistController(EgovWorkHistService workHistService) {
        this.workHistService = workHistService;
    }

    /** 사용자 업무이력 목록 (한 쪽씩). */
    @GetMapping("/user")
    @PrvcAccess(pageUrl = PAGE_URL, type = AccessHistCode.PRCS_READ)
    public AccessHistPageResponse<UserWorkHistResponse> userList(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDe,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDe,
            @RequestParam(required = false) String authCd,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return PrvcAccessContext.counted(workHistService.selectUserWorkHistList(
                new AccessHistSearchRequest(fromDe, toDe, authCd, null, page, size)));
    }

    /** 사용자 업무이력 엑셀. 화면에 보이는 쪽이 아니라 조건에 맞는 전부가 담긴다. */
    @GetMapping("/user/excel")
    @PrvcAccess(pageUrl = PAGE_URL, type = AccessHistCode.PRCS_DOWNLOAD)
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_HIST, type = WorkHistCode.TYPE_DOWNLOAD,
            work = "사용자 업무이력 다운로드")
    public ResponseEntity<byte[]> userExcel(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDe,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDe,
            @RequestParam(required = false) String authCd) {
        AccessHistSearchRequest request = new AccessHistSearchRequest(fromDe, toDe, authCd, null, null, null);
        return AccessHistExcelFile.of("사용자업무이력", request, workHistService.selectUserWorkHistExcel(request));
    }

    /** 관리자 업무이력 목록 (한 쪽씩). */
    @GetMapping("/admin")
    @PrvcAccess(pageUrl = PAGE_URL, type = AccessHistCode.PRCS_READ)
    public AccessHistPageResponse<AdminWorkHistResponse> adminList(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDe,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDe,
            @RequestParam(required = false) String rslt,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return PrvcAccessContext.counted(workHistService.selectAdminWorkHistList(
                new AccessHistSearchRequest(fromDe, toDe, null, rslt, page, size)));
    }

    /** 관리자 업무이력 엑셀. 화면에 보이는 쪽이 아니라 조건에 맞는 전부가 담긴다. */
    @GetMapping("/admin/excel")
    @PrvcAccess(pageUrl = PAGE_URL, type = AccessHistCode.PRCS_DOWNLOAD)
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_HIST, type = WorkHistCode.TYPE_DOWNLOAD,
            work = "관리자 업무이력 다운로드")
    public ResponseEntity<byte[]> adminExcel(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDe,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDe,
            @RequestParam(required = false) String rslt) {
        AccessHistSearchRequest request = new AccessHistSearchRequest(fromDe, toDe, null, rslt, null, null);
        return AccessHistExcelFile.of("관리자업무이력", request, workHistService.selectAdminWorkHistExcel(request));
    }
}
