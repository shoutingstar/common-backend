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

import jakarta.validation.Valid;

/**
 * 직위관리 API.
 * 경로 전체가 관리자 전용이라 WebMvcConfig 의 adminInterceptor 가 막는다.
 */
@RestController
@RequestMapping("/api/jbps")
public class EgovJbpsController {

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
    @ResponseStatus(HttpStatus.CREATED)
    public JbpsResponse create(@Valid @RequestBody JbpsRequest request) {
        return jbpsService.insertJbps(request);
    }

    @PutMapping("/{jbpsId}")
    public JbpsResponse update(@PathVariable Long jbpsId, @Valid @RequestBody JbpsRequest request) {
        return jbpsService.updateJbps(jbpsId, request);
    }

    @DeleteMapping("/{jbpsId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long jbpsId) {
        jbpsService.deleteJbps(jbpsId);
    }
}
