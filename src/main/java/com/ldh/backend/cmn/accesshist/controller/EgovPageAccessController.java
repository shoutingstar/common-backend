package com.ldh.backend.cmn.accesshist.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ldh.backend.cmn.accesshist.dto.PageAccessRequest;
import com.ldh.backend.cmn.accesshist.service.EgovPageAccessHistService;
import com.ldh.backend.cmn.interceptor.AuthInterceptor;
import com.ldh.backend.cmn.util.ClientIpUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * 화면이 열렸다고 알리는 API. 로그인한 모든 사용자가 부른다.
 * 이력 조회(/api/access-hist)는 관리자 전용이라 경로를 따로 두었다.
 */
@RestController
@RequestMapping("/api/page-access")
public class EgovPageAccessController {

    private final EgovPageAccessHistService pageAccessHistService;

    public EgovPageAccessController(EgovPageAccessHistService pageAccessHistService) {
        this.pageAccessHistService = pageAccessHistService;
    }

    @PostMapping
    public ResponseEntity<Void> record(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @Valid @RequestBody PageAccessRequest request,
            HttpServletRequest httpRequest) {
        pageAccessHistService.insertPageAccess(userId, request.pageUrl(), ClientIpUtil.resolve(httpRequest));
        return ResponseEntity.noContent().build();
    }
}
