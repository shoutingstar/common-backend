package com.ldh.backend.cmn.administcode.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ldh.backend.cmn.administcode.dto.AdministCodePageResponse;
import com.ldh.backend.cmn.administcode.dto.AdministCodeRequest;
import com.ldh.backend.cmn.administcode.dto.AdministCodeResponse;
import com.ldh.backend.cmn.administcode.dto.AdministCodeSearchRequest;
import com.ldh.backend.cmn.administcode.dto.AdministCodeSyncResponse;
import com.ldh.backend.cmn.administcode.service.EgovAdministCodeService;
import com.ldh.backend.cmn.administcode.util.AdministCodeType;
import com.ldh.backend.cmn.workhist.annotation.WorkHist;
import com.ldh.backend.cmn.workhist.util.WorkHistCode;

import jakarta.validation.Valid;

/**
 * 행정코드관리 API (법정동·행정동).
 * 경로 전체가 관리자 전용이라 WebMvcConfig 의 adminInterceptor 가 막는다.
 */
@RestController
@RequestMapping("/api/administ-codes")
public class EgovAdministCodeController {

    /** 행정코드관리 화면 경로 (cmn_program.program_url). 업무 이력에 메뉴 이름으로 남는다. */
    private static final String PAGE_URL = "/system/administ-code";

    private final EgovAdministCodeService administCodeService;

    public EgovAdministCodeController(EgovAdministCodeService administCodeService) {
        this.administCodeService = administCodeService;
    }

    /** 조건에 맞는 목록 한 쪽. keyword 는 지역명 일부나 코드 앞자리다. */
    @GetMapping
    public AdministCodePageResponse list(
            @RequestParam(required = false) String zoneSeCd,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String useYn,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return administCodeService.selectAdministCodeList(
                new AdministCodeSearchRequest(zoneSeCd, keyword, useYn, page, size));
    }

    /** 화면의 구분 선택상자에 쓸 목록과, 동기화를 쓸 수 있는지 여부. */
    @GetMapping("/codes")
    public Map<String, Object> codes() {
        return Map.of(
                "seCodes", AdministCodeType.seCodes(),
                "syncAvailable", administCodeService.isSyncAvailable());
    }

    @GetMapping("/{administCodeId}")
    public AdministCodeResponse detail(@PathVariable Long administCodeId) {
        return administCodeService.selectAdministCode(administCodeId);
    }

    @PostMapping
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_ADMINIST_CODE, type = WorkHistCode.TYPE_CREATE,
            work = "행정코드 등록")
    @ResponseStatus(HttpStatus.CREATED)
    public AdministCodeResponse create(@Valid @RequestBody AdministCodeRequest request) {
        return administCodeService.insertAdministCode(request);
    }

    @PutMapping("/{administCodeId}")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_ADMINIST_CODE, type = WorkHistCode.TYPE_UPDATE,
            work = "행정코드 수정")
    public AdministCodeResponse update(@PathVariable Long administCodeId,
            @Valid @RequestBody AdministCodeRequest request) {
        return administCodeService.updateAdministCode(administCodeId, request);
    }

    @DeleteMapping("/{administCodeId}")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_ADMINIST_CODE, type = WorkHistCode.TYPE_DELETE,
            work = "행정코드 삭제")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long administCodeId) {
        administCodeService.deleteAdministCode(administCodeId);
    }

    /** 공공데이터에서 법정동 전체를 받아 와 달라진 것만 반영한다. */
    @PostMapping("/sync")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_ADMINIST_CODE, type = WorkHistCode.TYPE_UPDATE,
            work = "법정동코드 동기화")
    public AdministCodeSyncResponse sync() {
        return administCodeService.syncLegalDong();
    }
}
