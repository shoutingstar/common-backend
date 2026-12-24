package com.ldh.backend.cmn.jbps.controller;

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

import com.ldh.backend.cmn.jbps.dto.JbpsRequest;
import com.ldh.backend.cmn.jbps.dto.JbpsResponse;
import com.ldh.backend.cmn.jbps.service.EgovJbpsService;
import com.ldh.backend.cmn.workhist.annotation.WorkHist;
import com.ldh.backend.cmn.workhist.util.WorkHistCode;

import jakarta.validation.Valid;

/**
 * 직위관리 API.
 * 경로 전체가 관리자 전용이라 WebMvcConfig 의 adminInterceptor 가 막는다.
 */
@RestController
@RequestMapping("/api/jbps")
public class EgovJbpsController {

    /** 직위관리 화면 경로 (cmn_program.program_url). 업무 이력에 메뉴 이름으로 남는다. */
    private static final String PAGE_URL = "/system/jbps";

    private final EgovJbpsService jbpsService;

    public EgovJbpsController(EgovJbpsService jbpsService) {
        this.jbpsService = jbpsService;
    }

    @GetMapping
    public List<JbpsResponse> list() {
        return jbpsService.selectJbpsList();
    }

    @GetMapping("/{jbpsId}")
    public JbpsResponse detail(@PathVariable Long jbpsId) {
        return jbpsService.selectJbps(jbpsId);
    }

    @PostMapping
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_JBPS, type = WorkHistCode.TYPE_CREATE,
            work = "직위 등록")
    @ResponseStatus(HttpStatus.CREATED)
    public JbpsResponse create(@Valid @RequestBody JbpsRequest request) {
        return jbpsService.insertJbps(request);
    }

    @PutMapping("/{jbpsId}")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_JBPS, type = WorkHistCode.TYPE_UPDATE,
            work = "직위 수정")
    public JbpsResponse update(@PathVariable Long jbpsId, @Valid @RequestBody JbpsRequest request) {
        return jbpsService.updateJbps(jbpsId, request);
    }

    @DeleteMapping("/{jbpsId}")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_JBPS, type = WorkHistCode.TYPE_DELETE,
            work = "직위 삭제")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long jbpsId) {
        jbpsService.deleteJbps(jbpsId);
    }
}
