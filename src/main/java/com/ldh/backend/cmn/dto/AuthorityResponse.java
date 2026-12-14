package com.ldh.backend.cmn.dto;

import com.ldh.backend.cmn.vo.AuthorityVO;

/** 권한 응답. */
public record AuthorityResponse(
        String authCd,
        String authNm,
        String authDc,
        String useYn) {

    public static AuthorityResponse from(AuthorityVO authority) {
        return new AuthorityResponse(
                authority.getAuthCd(),
                authority.getAuthNm(),
                authority.getAuthDc(),
                authority.getUseYn());
    }
}
