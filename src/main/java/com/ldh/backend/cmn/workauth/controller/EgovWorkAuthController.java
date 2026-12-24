package com.ldh.backend.cmn.workauth.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ldh.backend.cmn.workauth.dto.WorkAuthRequest;
import com.ldh.backend.cmn.workauth.dto.WorkAuthResponse;
import com.ldh.backend.cmn.workauth.service.EgovWorkAuthService;
import com.ldh.backend.cmn.workhist.annotation.WorkHist;
import com.ldh.backend.cmn.workhist.util.WorkHistCode;

import jakarta.validation.Valid;

/**
 * 업무권한관리 API.
 * 경로 전체가 관리자 전용이라 WebMvcConfig 의 adminInterceptor 가 막는다.
 */
@RestController
@RequestMapping("/api/work-auths")
public class EgovWorkAuthController {

    /** 업무권한관리 화면 경로 (cmn_program.program_url). 업무 이력에 메뉴 이름으로 남는다. */
    private static final String PAGE_URL = "/system/work-auth";

    private final EgovWorkAuthService workAuthService;

    public EgovWorkAuthController(EgovWorkAuthService workAuthService) {
        this.workAuthService = workAuthService;
    }

    @GetMapping
    public List<WorkAuthResponse> list() {
        return workAuthService.selectWorkAuthList();
    }

    @GetMapping("/{workAuthId}")
    public WorkAuthResponse detail(@PathVariable Long workAuthId) {
        return workAuthService.selectWorkAuth(workAuthId);
    }

    @PostMapping
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_WORK_AUTH, type = WorkHistCode.TYPE_CREATE,
            work = "업무권한 등록")
    @ResponseStatus(HttpStatus.CREATED)
    public WorkAuthResponse create(@Valid @RequestBody WorkAuthRequest request) {
        return workAuthService.insertWorkAuth(request);
    }

    @PutMapping("/{workAuthId}")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_WORK_AUTH, type = WorkHistCode.TYPE_UPDATE,
            work = "업무권한 수정")
    public WorkAuthResponse update(@PathVariable Long workAuthId, @Valid @RequestBody WorkAuthRequest request) {
        return workAuthService.updateWorkAuth(workAuthId, request);
    }

    @DeleteMapping("/{workAuthId}")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_WORK_AUTH, type = WorkHistCode.TYPE_DELETE,
            work = "업무권한 삭제")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long workAuthId) {
        workAuthService.deleteWorkAuth(workAuthId);
    }
}
