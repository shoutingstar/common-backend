package com.ldh.backend.cmn.login.dto;

/** 아이디 중복확인 결과. */
public record IdCheckResponse(String loginId, boolean available) {
}
