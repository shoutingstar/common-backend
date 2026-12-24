package com.ldh.backend.cmn.authhist.controller;

import java.time.LocalDate;
import java.util.Collections;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ldh.backend.cmn.accesshist.annotation.PrvcAccess;
import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;
import com.ldh.backend.cmn.accesshist.util.AccessHistCode;
import com.ldh.backend.cmn.accesshist.util.AccessHistExcelFile;
import com.ldh.backend.cmn.accesshist.util.PrvcAccessContext;
import com.ldh.backend.cmn.accesshist.util.PrvcSubject;
import com.ldh.backend.cmn.authhist.dto.AuthChgHistResponse;
import com.ldh.backend.cmn.authhist.dto.UseAplyHistResponse;
import com.ldh.backend.cmn.authhist.dto.UseAplyRsltRequest;
import com.ldh.backend.cmn.authhist.service.EgovAuthChgHistService;
import com.ldh.backend.cmn.authhist.service.EgovUseAplyHistService;
import com.ldh.backend.cmn.interceptor.AuthInterceptor;
import com.ldh.backend.cmn.util.ClientIpUtil;
import com.ldh.backend.cmn.workhist.annotation.WorkHist;
import com.ldh.backend.cmn.workhist.util.WorkHistCode;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * 접근권한이력조회 API (이용신청 / 권한변경).
 * 경로 전체가 관리자 전용이라 WebMvcConfig 의 adminInterceptor 가 막는다.
 */
@RestController
@RequestMapping("/api/auth-hist")
public class EgovAuthHistController {

    /** 접근권한이력조회 화면 경로 (cmn_program.program_url). */
    private static final String PAGE_URL = "/system/auth-hist";

    private final EgovUseAplyHistService useAplyHistService;
    private final EgovAuthChgHistService authChgHistService;

    public EgovAuthHistController(EgovUseAplyHistService useAplyHistService,
            EgovAuthChgHistService authChgHistService) {
        this.useAplyHistService = useAplyHistService;
        this.authChgHistService = authChgHistService;
    }

    /** 이용 신청을 승인하거나 반려한다. */
    @PutMapping("/use-aply/{useAplyHistId}")
    @PrvcAccess(pageUrl = PAGE_URL, type = AccessHistCode.PRCS_UPDATE)
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_USE_APLY, type = WorkHistCode.TYPE_UPDATE,
            work = "이용 신청 처리")
    public UseAplyHistResponse updateAprvRslt(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long adminUserId,
            @PathVariable Long useAplyHistId,
            @Valid @RequestBody UseAplyRsltRequest request,
            HttpServletRequest httpRequest) {
        UseAplyHistResponse response = useAplyHistService.updateAprvRslt(
                adminUserId, useAplyHistId, request, ClientIpUtil.resolve(httpRequest));
        PrvcAccessContext.record(1,
                Collections.singletonList(PrvcSubject.label(response.userNm(), response.loginId())));
        return response;
    }

    /** 이용신청이력 목록 (한 쪽씩). */
    @GetMapping("/use-aply")
    @PrvcAccess(pageUrl = PAGE_URL, type = AccessHistCode.PRCS_READ)
    public AccessHistPageResponse<UseAplyHistResponse> useAplyList(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDe,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDe,
            @RequestParam(required = false) String authCd,
            @RequestParam(required = false) String rslt,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return PrvcAccessContext.counted(useAplyHistService.selectUseAplyHistList(
                new AccessHistSearchRequest(fromDe, toDe, authCd, rslt, page, size)));
    }

    /** 이용신청이력 엑셀. 화면에 보이는 쪽이 아니라 조건에 맞는 전부가 담긴다. */
    @GetMapping("/use-aply/excel")
    @PrvcAccess(pageUrl = PAGE_URL, type = AccessHistCode.PRCS_DOWNLOAD)
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_HIST, type = WorkHistCode.TYPE_DOWNLOAD,
            work = "이용신청이력 다운로드")
    public ResponseEntity<byte[]> useAplyExcel(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDe,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDe,
            @RequestParam(required = false) String authCd,
            @RequestParam(required = false) String rslt) {
        AccessHistSearchRequest request = new AccessHistSearchRequest(fromDe, toDe, authCd, rslt, null, null);
        return AccessHistExcelFile.of("이용신청이력", request, useAplyHistService.selectUseAplyHistExcel(request));
    }

    /** 권한변경이력 목록 (한 쪽씩). */
    @GetMapping("/auth-chg")
    @PrvcAccess(pageUrl = PAGE_URL, type = AccessHistCode.PRCS_READ)
    public AccessHistPageResponse<AuthChgHistResponse> authChgList(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDe,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDe,
            @RequestParam(required = false) String authCd,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return PrvcAccessContext.counted(authChgHistService.selectAuthChgHistList(
                new AccessHistSearchRequest(fromDe, toDe, authCd, null, page, size)));
    }

    /** 권한변경이력 엑셀. 화면에 보이는 쪽이 아니라 조건에 맞는 전부가 담긴다. */
    @GetMapping("/auth-chg/excel")
    @PrvcAccess(pageUrl = PAGE_URL, type = AccessHistCode.PRCS_DOWNLOAD)
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_HIST, type = WorkHistCode.TYPE_DOWNLOAD,
            work = "권한변경이력 다운로드")
    public ResponseEntity<byte[]> authChgExcel(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDe,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDe,
            @RequestParam(required = false) String authCd) {
        AccessHistSearchRequest request = new AccessHistSearchRequest(fromDe, toDe, authCd, null, null, null);
        return AccessHistExcelFile.of("권한변경이력", request, authChgHistService.selectAuthChgHistExcel(request));
    }
}
