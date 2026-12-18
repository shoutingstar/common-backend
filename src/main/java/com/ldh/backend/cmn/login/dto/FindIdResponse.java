package com.ldh.backend.cmn.login.dto;

import java.time.OffsetDateTime;

/**
 * 아이디 찾기 결과.
 *
 * @param loginId 찾은 아이디
 * @param regDt   가입일시. 아이디가 여러 개일 때 어느 것인지 가늠하는 데 쓴다
 */
public record FindIdResponse(String loginId, OffsetDateTime regDt) {
}
