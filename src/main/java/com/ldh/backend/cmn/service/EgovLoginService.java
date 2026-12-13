package com.ldh.backend.cmn.service;

import com.ldh.backend.cmn.dto.LoginRequest;
import com.ldh.backend.cmn.dto.LoginResult;
import com.ldh.backend.cmn.dto.SignupRequest;
import com.ldh.backend.cmn.dto.UserResponse;

/** 로그인·회원가입 등 인증 공통 서비스 인터페이스. */
public interface EgovLoginService {

    /** 회원가입. 비밀번호는 BCrypt 해시로 저장한다. */
    UserResponse insertUser(SignupRequest request);

    /** 로그인. 성공 시 Access/Refresh 토큰을 발급한다. */
    LoginResult login(LoginRequest request);

    /** Refresh 토큰으로 Access 토큰을 재발급한다. 기존 Refresh 토큰은 폐기한다(회전). */
    LoginResult refresh(String refreshToken);

    /** 로그아웃. 전달된 Refresh 토큰을 폐기한다. */
    void logout(String refreshToken);

    /** 사용자 일련번호로 사용자 정보를 조회한다. */
    UserResponse selectUser(Long userId);
}
