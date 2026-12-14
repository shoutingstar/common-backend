package com.ldh.backend.cmn.service;

import java.util.List;

import com.ldh.backend.cmn.dto.AuthorityResponse;
import com.ldh.backend.cmn.dto.UserResponse;

/** 권한 관리 서비스 인터페이스. */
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

    /** 사용자 목록 (권한 부여 화면용). */
    List<UserResponse> selectUserList();

    /** 사용자에게 권한을 부여한다. */
    UserResponse updateUserAuthority(Long userId, String authCd);

    /** 해당 사용자가 관리자 권한인지. */
    boolean isAdmin(Long userId);
}
