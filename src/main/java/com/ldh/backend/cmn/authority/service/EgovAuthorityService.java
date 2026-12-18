package com.ldh.backend.cmn.authority.service;

import java.util.List;

import com.ldh.backend.cmn.authority.dto.AuthorityResponse;

/** 권한 관리 서비스 인터페이스. 권한 목록과 권한-메뉴 매핑을 담당한다. */
public interface EgovAuthorityService {

    /** 관리자 권한 코드. 메뉴관리 등 시스템 기능은 이 권한만 쓸 수 있다. */
    String ADMIN_AUTH_CD = "ADMIN";

    /** 가입 직후 기본으로 주는 권한 코드. */
    String DEFAULT_AUTH_CD = "USER";

    List<AuthorityResponse> selectAuthorityList();

    /** 권한에 매핑된 메뉴 일련번호 목록. */
    List<Long> selectMenuIds(String authCd);

    /** 권한의 메뉴 매핑을 전달받은 목록으로 통째로 교체한다. */
    void updateMenuIds(String authCd, List<Long> menuIds);
}
