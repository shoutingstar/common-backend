package com.ldh.backend.cmn.login.service;

import com.ldh.backend.cmn.login.dto.FindIdResponse;
import com.ldh.backend.cmn.login.dto.IdCheckResponse;
import com.ldh.backend.cmn.login.dto.PasswordResetRequest;
import com.ldh.backend.cmn.login.dto.LoginRequest;
import com.ldh.backend.cmn.login.dto.LoginResult;
import com.ldh.backend.cmn.login.dto.SignupOptionsResponse;
import com.ldh.backend.cmn.login.dto.SignupRequest;
import com.ldh.backend.cmn.user.dto.UserResponse;

/** 로그인·회원가입 등 인증 공통 서비스 인터페이스. */
public interface EgovLoginService {

    /** 아이디를 쓸 수 있는지 확인한다. */
    IdCheckResponse checkLoginId(String loginId);

    /**
     * 이메일로 인증코드를 보낸다. 같은 이메일·목적의 이전 코드는 만료시킨다.
     *
     * @param purpose EmailAuthPurpose 의 값. 가입용은 아직 가입하지 않은 이메일이어야 하고,
     *                아이디 찾기·비밀번호 재설정은 반대로 가입한 이메일이어야 한다.
     */
    void sendEmailCode(String email, String purpose);

    /** 인증코드를 확인한다. 맞으면 그 이메일은 해당 목적으로 인증된 상태가 된다. */
    void verifyEmailCode(String email, String code, String purpose);

    /** 아이디 찾기. 인증코드를 다시 확인한 뒤 그 이메일의 아이디를 돌려준다. */
    FindIdResponse findLoginId(String email, String code);

    /**
     * 비밀번호 재설정. 인증코드를 다시 확인한 뒤 비밀번호를 바꾼다.
     * 바꾼 뒤에는 그 계정의 Refresh 토큰을 모두 폐기하고 쓴 인증코드를 만료시킨다.
     */
    void resetPassword(PasswordResetRequest request);

    /** 회원가입 화면에서 고를 계정권한·부서·업무권한. */
    SignupOptionsResponse selectSignupOptions();

    /**
     * 회원가입(이용 신청). 비밀번호는 BCrypt 해시로 저장한다.
     * 승인대기 계정이 되고, 관리자가 승인해야 로그인할 수 있다.
     */
    UserResponse insertUser(SignupRequest request, String accessIp);

    /** 로그인. 성공 시 Access/Refresh 토큰을 발급한다. */
    LoginResult login(LoginRequest request, String accessIp);

    /** Refresh 토큰으로 Access 토큰을 재발급한다. 기존 Refresh 토큰은 폐기한다(회전). */
    LoginResult refresh(String refreshToken);

    /** 로그아웃. 전달된 Refresh 토큰을 폐기한다. */
    void logout(String refreshToken);
}
