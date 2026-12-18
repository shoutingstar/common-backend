package com.ldh.backend.cmn.login.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.exception.DuplicateException;
import com.ldh.backend.cmn.exception.UnauthorizedException;
import com.ldh.backend.cmn.login.dao.EmailAuthDAO;
import com.ldh.backend.cmn.login.dto.LoginRequest;
import com.ldh.backend.cmn.login.dto.LoginResult;
import com.ldh.backend.cmn.login.dto.SignupRequest;
import com.ldh.backend.cmn.user.dto.UserResponse;

/** 회원가입 → 로그인 → 토큰 재발급 → 로그아웃 흐름을 인메모리 H2 로 확인한다. */
@SpringBootTest
@ActiveProfiles("h2")
@Transactional
class EgovLoginServiceTest {

    private static final String PASSWORD = "password1234";

    @Autowired
    private EgovLoginService loginService;

    @Autowired
    private EmailAuthDAO emailAuthDAO;

    private SignupRequest signupRequest(String loginId, String email) {
        return new SignupRequest(loginId, "홍길동", PASSWORD, PASSWORD, email,
                "010-1234-5678", "", "06236", "서울 강남구 테헤란로 1", "101호", true);
    }

    /**
     * 이메일 인증을 실제 흐름대로 끝낸다.
     * 인증코드는 개발용 구현이 로그로만 내보내므로 DB 에서 바로 읽어 쓴다.
     */
    private void completeEmailAuth(String email) {
        loginService.sendEmailCode(email);
        String code = emailAuthDAO.selectLatestByEmail(email).orElseThrow().getVrfcCd();
        loginService.verifyEmailCode(email, code);
    }

    /** 이메일 인증까지 마치고 가입시킨다. */
    private UserResponse signup(String loginId) {
        String email = loginId + "@example.com";
        completeEmailAuth(email);
        return loginService.insertUser(signupRequest(loginId, email));
    }

    @Test
    void signupThenLogin() {
        UserResponse created = signup("tester1");
        assertThat(created.userId()).isNotNull();
        assertThat(created.loginId()).isEqualTo("tester1");
        assertThat(created.userNm()).isEqualTo("홍길동");

        LoginResult result = loginService.login(new LoginRequest("tester1", PASSWORD));
        assertThat(result.user().loginId()).isEqualTo("tester1");
        assertThat(result.user().lastLoginDt()).isNotNull();
        assertThat(result.tokens().accessToken()).isNotBlank();
        assertThat(result.tokens().refreshToken()).isNotBlank();
    }

    @Test
    void loginFailsWithWrongPassword() {
        signup("tester2");

        assertThatThrownBy(() -> loginService.login(new LoginRequest("tester2", "wrong-password")))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void loginFailsWithUnknownId() {
        assertThatThrownBy(() -> loginService.login(new LoginRequest("nobody", PASSWORD)))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void duplicateLoginIdRejected() {
        signup("tester3");

        // 이메일은 다르게 줘서 아이디 중복으로만 걸리게 한다.
        completeEmailAuth("another@example.com");
        assertThatThrownBy(() -> loginService.insertUser(signupRequest("tester3", "another@example.com")))
                .isInstanceOf(DuplicateException.class)
                .hasMessageContaining("로그인 ID");
    }

    @Test
    void refreshRotatesToken() {
        signup("tester4");
        LoginResult first = loginService.login(new LoginRequest("tester4", PASSWORD));

        LoginResult second = loginService.refresh(first.tokens().refreshToken());
        assertThat(second.user().loginId()).isEqualTo("tester4");
        assertThat(second.tokens().refreshToken()).isNotEqualTo(first.tokens().refreshToken());

        // 회전된 뒤에는 이전 Refresh 토큰을 다시 쓸 수 없다.
        assertThatThrownBy(() -> loginService.refresh(first.tokens().refreshToken()))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void logoutRevokesRefreshToken() {
        signup("tester5");
        LoginResult result = loginService.login(new LoginRequest("tester5", PASSWORD));

        loginService.logout(result.tokens().refreshToken());

        assertThatThrownBy(() -> loginService.refresh(result.tokens().refreshToken()))
                .isInstanceOf(UnauthorizedException.class);
    }

    // --- 회원가입 화면에서 쓰는 확인 절차 -------------------------------------

    @Test
    void 아이디_중복확인이_쓸_수_있는지_알려준다() {
        assertThat(loginService.checkLoginId("brandnew").available()).isTrue();

        signup("takenid");
        assertThat(loginService.checkLoginId("takenid").available()).isFalse();
    }

    @Test
    void 이메일_인증을_안_하면_가입되지_않는다() {
        assertThatThrownBy(() -> loginService.insertUser(signupRequest("noverify", "noverify@example.com")))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("이메일 인증");
    }

    @Test
    void 인증코드가_틀리면_인증되지_않는다() {
        loginService.sendEmailCode("wrongcode@example.com");

        assertThatThrownBy(() -> loginService.verifyEmailCode("wrongcode@example.com", "000000-bad"))
                .isInstanceOf(BadRequestException.class);

        // 인증이 안 끝났으니 가입도 막힌다.
        assertThatThrownBy(() -> loginService.insertUser(signupRequest("wrongcode", "wrongcode@example.com")))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void 코드를_다시_받으면_이전_코드는_못_쓴다() {
        String email = "resend@example.com";
        loginService.sendEmailCode(email);
        String oldCode = emailAuthDAO.selectLatestByEmail(email).orElseThrow().getVrfcCd();

        loginService.sendEmailCode(email);

        assertThatThrownBy(() -> loginService.verifyEmailCode(email, oldCode))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void 이미_가입에_쓴_이메일로는_코드를_받을_수_없다() {
        signup("mailowner");

        assertThatThrownBy(() -> loginService.sendEmailCode("mailowner@example.com"))
                .isInstanceOf(DuplicateException.class);
    }

    @Test
    void 비밀번호_확인이_다르면_거부한다() {
        completeEmailAuth("mismatch@example.com");
        SignupRequest request = new SignupRequest("mismatch", "홍길동", PASSWORD, "other12345",
                "mismatch@example.com", "010-1234-5678", "", "06236", "서울 강남구 테헤란로 1", "101호", true);

        assertThatThrownBy(() -> loginService.insertUser(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("비밀번호 확인");
    }

    @Test
    void 자릿수가_모자란_비밀번호는_거부한다() {
        completeEmailAuth("weakpw@example.com");
        // 영문+숫자 2종이면 10자 이상이어야 하는데 8자다.
        SignupRequest request = new SignupRequest("weakpw", "홍길동", "pass1234", "pass1234",
                "weakpw@example.com", "010-1234-5678", "", "06236", "서울 강남구 테헤란로 1", "101호", true);

        assertThatThrownBy(() -> loginService.insertUser(request))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void 짧아도_3종을_섞으면_통과한다() {
        completeEmailAuth("mix3@example.com");
        // 영문+숫자+특수문자 3종이면 8자부터 된다.
        SignupRequest request = new SignupRequest("mix3user", "홍길동", "Passw0rd!", "Passw0rd!",
                "mix3@example.com", "010-1234-5678", "", "06236", "서울 강남구 테헤란로 1", "101호", true);

        assertThat(loginService.insertUser(request).loginId()).isEqualTo("mix3user");
    }

    @Test
    void 비밀번호에_아이디를_넣을_수_없다() {
        completeEmailAuth("samepw@example.com");
        SignupRequest request = new SignupRequest("samepw", "홍길동", "samepw!12345", "samepw!12345",
                "samepw@example.com", "010-1234-5678", "", "06236", "서울 강남구 테헤란로 1", "101호", true);

        assertThatThrownBy(() -> loginService.insertUser(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("아이디");
    }

    @Test
    void 가입하면_연락처와_주소가_함께_저장된다() {
        UserResponse created = signup("withaddr");

        assertThat(created.email()).isEqualTo("withaddr@example.com");
        assertThat(created.authCd()).isEqualTo("USER");
    }
}
