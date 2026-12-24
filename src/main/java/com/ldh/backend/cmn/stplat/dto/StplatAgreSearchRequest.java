package com.ldh.backend.cmn.stplat.dto;

import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;

/**
 * 동의 이력 조회 조건.
 *
 * @param period       기간과 쪽. 접속이력과 같은 규칙을 쓴다.
 * @param frstStplatId 약관. 모든 버전을 함께 찾는다. 비우면 가리지 않는다.
 * @param keyword      이름이나 아이디의 일부
 */
public record StplatAgreSearchRequest(AccessHistSearchRequest period, Long frstStplatId, String keyword) {
}
