package com.ldh.backend.cmn.user.service;

import java.util.List;

import com.ldh.backend.cmn.user.dto.UserResponse;

/** 사용자 관리 서비스 인터페이스. 사용자 조회와 권한 부여를 담당한다. */
public interface EgovUserService {

    /** 사용자 목록 (권한 부여 화면용). */
    List<UserResponse> selectUserList();

    /** 사용자 일련번호로 사용자 정보를 조회한다. */
    UserResponse selectUser(Long userId);

    /** 사용자에게 권한을 부여한다. */
    UserResponse updateUserAuthority(Long userId, String authCd);

    /** 해당 사용자가 관리자 권한인지. */
    boolean isAdmin(Long userId);
}
