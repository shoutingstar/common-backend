package com.ldh.backend.cmn.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ldh.backend.cmn.dto.UserAuthorityRequest;
import com.ldh.backend.cmn.dto.UserResponse;
import com.ldh.backend.cmn.service.EgovAuthorityService;

import jakarta.validation.Valid;

/** 사용자 API. 관리자 전용 (권한 부여용). */
@RestController
@RequestMapping("/api/users")
public class EgovUserController {

    private final EgovAuthorityService authorityService;

    public EgovUserController(EgovAuthorityService authorityService) {
        this.authorityService = authorityService;
    }

    @GetMapping
    public List<UserResponse> users() {
        return authorityService.selectUserList();
    }

    /** 사용자에게 권한을 부여한다. */
    @PutMapping("/{userId}/authority")
    public UserResponse grantAuthority(@PathVariable Long userId,
            @Valid @RequestBody UserAuthorityRequest request) {
        return authorityService.updateUserAuthority(userId, request.authCd());
    }
}
