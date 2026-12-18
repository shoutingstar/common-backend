package com.ldh.backend.cmn.login.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.login.dto.LoginRequest;
import com.ldh.backend.cmn.login.dto.LoginResult;
import com.ldh.backend.cmn.login.dto.SignupRequest;
import com.ldh.backend.cmn.user.dto.UserResponse;
import com.ldh.backend.cmn.exception.DuplicateException;
import com.ldh.backend.cmn.exception.UnauthorizedException;

/** 회원가입 → 로그인 → 토큰 재발급 → 로그아웃 흐름을 인메모리 H2 로 확인한다. */
@SpringBootTest
@ActiveProfiles("h2")
@Transactional
class EgovLoginServiceTest {

    @Autowired
    private EgovLoginService loginService;

    private SignupRequest signupRequest(String loginId) {
        return new SignupRequest(loginId, "홍길동", "password1234", "hong@example.com");
    }

    @Test
    void signupThenLogin() {
        UserResponse created = loginService.insertUser(signupRequest("tester1"));
        assertThat(created.userId()).isNotNull();
        assertThat(created.loginId()).isEqualTo("tester1");
        assertThat(created.userNm()).isEqualTo("홍길동");

        LoginResult result = loginService.login(new LoginRequest("tester1", "password1234"));
        assertThat(result.user().loginId()).isEqualTo("tester1");
        assertThat(result.user().lastLoginDt()).isNotNull();
        assertThat(result.tokens().accessToken()).isNotBlank();
        assertThat(result.tokens().refreshToken()).isNotBlank();
    }

    @Test
    void loginFailsWithWrongPassword() {
        loginService.insertUser(signupRequest("tester2"));

        assertThatThrownBy(() -> loginService.login(new LoginRequest("tester2", "wrong-password")))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void loginFailsWithUnknownId() {
        assertThatThrownBy(() -> loginService.login(new LoginRequest("nobody", "password1234")))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void duplicateLoginIdRejected() {
        loginService.insertUser(signupRequest("tester3"));

        assertThatThrownBy(() -> loginService.insertUser(signupRequest("tester3")))
                .isInstanceOf(DuplicateException.class);
    }

    @Test
    void refreshRotatesToken() {
        loginService.insertUser(signupRequest("tester4"));
        LoginResult first = loginService.login(new LoginRequest("tester4", "password1234"));

        LoginResult second = loginService.refresh(first.tokens().refreshToken());
        assertThat(second.user().loginId()).isEqualTo("tester4");
        assertThat(second.tokens().refreshToken()).isNotEqualTo(first.tokens().refreshToken());

        // 회전된 뒤에는 이전 Refresh 토큰을 다시 쓸 수 없다.
        assertThatThrownBy(() -> loginService.refresh(first.tokens().refreshToken()))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void logoutRevokesRefreshToken() {
        loginService.insertUser(signupRequest("tester5"));
        LoginResult result = loginService.login(new LoginRequest("tester5", "password1234"));

        loginService.logout(result.tokens().refreshToken());

        assertThatThrownBy(() -> loginService.refresh(result.tokens().refreshToken()))
                .isInstanceOf(UnauthorizedException.class);
    }
}
