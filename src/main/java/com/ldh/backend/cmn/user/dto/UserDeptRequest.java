package com.ldh.backend.cmn.user.dto;

/**
 * 사용자의 소속 부서 지정 요청.
 * deptId 를 null 로 보내면 부서 미지정으로 되돌린다.
 */
public record UserDeptRequest(Long deptId) {
}
