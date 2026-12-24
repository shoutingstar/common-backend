package com.ldh.backend.cmn.ntcn.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ldh.backend.cmn.interceptor.AuthInterceptor;
import com.ldh.backend.cmn.ntcn.dto.NtcnListResponse;
import com.ldh.backend.cmn.ntcn.service.EgovNtcnService;

/**
 * 알림 API. 대상은 언제나 토큰에서 꺼낸 본인이다.
 * 읽음 처리는 업무가 아니라 업무 이력(@WorkHist)에 남기지 않는다.
 */
@RestController
@RequestMapping("/api/ntcns")
public class EgovNtcnController {

    private final EgovNtcnService ntcnService;

    public EgovNtcnController(EgovNtcnService ntcnService) {
        this.ntcnService = ntcnService;
    }

    @GetMapping
    public NtcnListResponse list(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId) {
        return ntcnService.selectMyNtcnList(userId);
    }

    @PutMapping("/{ntcnId}/read")
    public NtcnListResponse read(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @PathVariable Long ntcnId) {
        return ntcnService.updateRead(userId, ntcnId);
    }

    /** 화면에 보이던 가장 최근 알림까지 모두 읽음. */
    @PutMapping("/read-all")
    public NtcnListResponse readAll(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @RequestParam Long lastNtcnId) {
        return ntcnService.updateReadUpTo(userId, lastNtcnId);
    }
}
