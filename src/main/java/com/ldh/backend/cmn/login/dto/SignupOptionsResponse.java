package com.ldh.backend.cmn.login.dto;

import java.util.List;

/**
 * 회원가입 화면에서 고를 목록. 쓰는 것만 담는다.
 * 로그인 전에 내려가므로 번호와 이름만 준다. 설명이나 인원수를 넣지 않는다.
 */
public record SignupOptionsResponse(
        List<AuthorityOption> authorities,
        List<Option> depts,
        List<Option> workAuths) {

    public record AuthorityOption(String authCd, String authNm) {
    }

    public record Option(Long id, String name) {
    }
}
