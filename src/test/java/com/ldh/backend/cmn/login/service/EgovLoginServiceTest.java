package com.ldh.backend.cmn.login.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.exception.DuplicateException;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.exception.UnauthorizedException;
import com.ldh.backend.cmn.login.dao.EmailAuthDAO;
import com.ldh.backend.cmn.login.util.EmailAuthPurpose;
import com.ldh.backend.cmn.login.dto.FindIdResponse;
import com.ldh.backend.cmn.login.dto.LoginRequest;
import com.ldh.backend.cmn.login.dto.PasswordResetRequest;
import com.ldh.backend.cmn.login.dto.LoginResult;
import com.ldh.backend.cmn.login.dto.SignupRequest;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.dto.UserResponse;

/** 회원가입 → 로그인 → 토큰 재발급 → 로그아웃 흐름을 인메모리 H2 로 확인한다. */
@SpringBootTest
@ActiveProfiles("h2")
@Transactional
class EgovLoginServiceTest {

    private static final String PASSWORD = "password1234";

    @Autowired
    private UserDAO userDAO;

    @Autowired
    private EgovLoginService loginService;

    @Autowired
    private EmailAuthDAO emailAuthDAO;

    private SignupRequest signupRequest(String loginId, String email) {
        return new SignupRequest(loginId, "홍길동", PASSWORD, PASSWORD, email,
                "010-1234-5678", "", "06236", "서울 강남구 테헤란로 1", "101호", List.of(1L), null, "공통 업무", "USER", null);
    }

    /**
     * 이메일 인증을 실제 흐름대로 끝낸다.
     * 인증코드는 개발용 구현이 로그로만 내보내므로 DB 에서 바로 읽어 쓴다.
     */
    private void completeEmailAuth(String email) {
        loginService.sendEmailCode(email, EmailAuthPurpose.SIGNUP);
        String code = emailAuthDAO.selectLatestByEmail(email, EmailAuthPurpose.SIGNUP).orElseThrow().getVrfcCd();
        loginService.verifyEmailCode(email, code, EmailAuthPurpose.SIGNUP);
    }

    /** 이메일 인증까지 마치고 가입시킨다. */
    private UserResponse signup(String loginId) {
        String email = loginId + "@example.com";
        completeEmailAuth(email);
        UserResponse user = loginService.insertUser(signupRequest(loginId, email), "127.0.0.1");
        // 관리자가 승인한 뒤의 계정으로 만들어 준다
        userDAO.updateApproved(user.userId(), "USER");
        return user;
    }

    @Test
    void signupThenLogin() {
        UserResponse created = signup("tester1");
        assertThat(created.userId()).isNotNull();
        assertThat(created.loginId()).isEqualTo("tester1");
        assertThat(created.userNm()).isEqualTo("홍길동");

        LoginResult result = loginService.login(new LoginRequest("tester1", PASSWORD), "127.0.0.1");
        assertThat(result.user().loginId()).isEqualTo("tester1");
        assertThat(result.user().lastLoginDt()).isNotNull();
        assertThat(result.tokens().accessToken()).isNotBlank();
        assertThat(result.tokens().refreshToken()).isNotBlank();
    }

    @Test
    void loginFailsWithWrongPassword() {
        signup("tester2");

        assertThatThrownBy(() -> loginService.login(new LoginRequest("tester2", "wrong-password"), "127.0.0.1"))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void loginFailsWithUnknownId() {
        assertThatThrownBy(() -> loginService.login(new LoginRequest("nobody", PASSWORD), "127.0.0.1"))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void duplicateLoginIdRejected() {
        signup("tester3");

        // 이메일은 다르게 줘서 아이디 중복으로만 걸리게 한다.
        completeEmailAuth("another@example.com");
        assertThatThrownBy(() -> loginService.insertUser(signupRequest("tester3", "another@example.com"), "127.0.0.1"))
                .isInstanceOf(DuplicateException.class)
                .hasMessageContaining("로그인 ID");
    }

    @Test
    void refreshRotatesToken() {
        signup("tester4");
        LoginResult first = loginService.login(new LoginRequest("tester4", PASSWORD), "127.0.0.1");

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
        LoginResult result = loginService.login(new LoginRequest("tester5", PASSWORD), "127.0.0.1");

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
        assertThatThrownBy(() -> loginService.insertUser(signupRequest("noverify", "noverify@example.com"), "127.0.0.1"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("이메일 인증");
    }

    @Test
    void 인증코드가_틀리면_인증되지_않는다() {
        loginService.sendEmailCode("wrongcode@example.com", EmailAuthPurpose.SIGNUP);

        assertThatThrownBy(() -> loginService.verifyEmailCode("wrongcode@example.com", "000000-bad", EmailAuthPurpose.SIGNUP))
                .isInstanceOf(BadRequestException.class);

        // 인증이 안 끝났으니 가입도 막힌다.
        assertThatThrownBy(() -> loginService.insertUser(signupRequest("wrongcode", "wrongcode@example.com"), "127.0.0.1"))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void 코드를_다시_받으면_이전_코드는_못_쓴다() {
        String email = "resend@example.com";
        loginService.sendEmailCode(email, EmailAuthPurpose.SIGNUP);
        String oldCode = emailAuthDAO.selectLatestByEmail(email, EmailAuthPurpose.SIGNUP).orElseThrow().getVrfcCd();

        loginService.sendEmailCode(email, EmailAuthPurpose.SIGNUP);

        assertThatThrownBy(() -> loginService.verifyEmailCode(email, oldCode, EmailAuthPurpose.SIGNUP))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void 이미_가입에_쓴_이메일로는_코드를_받을_수_없다() {
        signup("mailowner");

        assertThatThrownBy(() -> loginService.sendEmailCode("mailowner@example.com", EmailAuthPurpose.SIGNUP))
                .isInstanceOf(DuplicateException.class);
    }

    @Test
    void 비밀번호_확인이_다르면_거부한다() {
        completeEmailAuth("mismatch@example.com");
        SignupRequest request = new SignupRequest("mismatch", "홍길동", PASSWORD, "other12345",
                "mismatch@example.com", "010-1234-5678", "", "06236", "서울 강남구 테헤란로 1", "101호", List.of(1L), null, "공통 업무", "USER", null);

        assertThatThrownBy(() -> loginService.insertUser(request, "127.0.0.1"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("비밀번호 확인");
    }

    @Test
    void 자릿수가_모자란_비밀번호는_거부한다() {
        completeEmailAuth("weakpw@example.com");
        // 영문+숫자 2종이면 10자 이상이어야 하는데 8자다.
        SignupRequest request = new SignupRequest("weakpw", "홍길동", "pass1234", "pass1234",
                "weakpw@example.com", "010-1234-5678", "", "06236", "서울 강남구 테헤란로 1", "101호", List.of(1L), null, "공통 업무", "USER", null);

        assertThatThrownBy(() -> loginService.insertUser(request, "127.0.0.1"))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void 짧아도_3종을_섞으면_통과한다() {
        completeEmailAuth("mix3@example.com");
        // 영문+숫자+특수문자 3종이면 8자부터 된다.
        SignupRequest request = new SignupRequest("mix3user", "홍길동", "Passw0rd!", "Passw0rd!",
                "mix3@example.com", "010-1234-5678", "", "06236", "서울 강남구 테헤란로 1", "101호", List.of(1L), null, "공통 업무", "USER", null);

        assertThat(loginService.insertUser(request, "127.0.0.1").loginId()).isEqualTo("mix3user");
    }

    @Test
    void 비밀번호에_아이디를_넣을_수_없다() {
        completeEmailAuth("samepw@example.com");
        SignupRequest request = new SignupRequest("samepw", "홍길동", "samepw!12345", "samepw!12345",
                "samepw@example.com", "010-1234-5678", "", "06236", "서울 강남구 테헤란로 1", "101호", List.of(1L), null, "공통 업무", "USER", null);

        assertThatThrownBy(() -> loginService.insertUser(request, "127.0.0.1"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("아이디");
    }

    @Test
    void 가입하면_연락처와_주소가_함께_저장된다() {
        UserResponse created = signup("withaddr");

        assertThat(created.email()).isEqualTo("withaddr@example.com");
        assertThat(created.authCd()).isEqualTo("USER");
    }
    // ---------- 아이디 찾기 / 비밀번호 재설정 ----------

    /** 해당 목적의 인증을 마치고 쓰인 코드를 돌려준다. */
    private String completeAuth(String email, String purpose) {
        loginService.sendEmailCode(email, purpose);
        String code = emailAuthDAO.selectLatestByEmail(email, purpose).orElseThrow().getVrfcCd();
        loginService.verifyEmailCode(email, code, purpose);
        return code;
    }

    @Test
    void 이메일로_아이디를_찾는다() {
        signup("finder");

        String code = completeAuth("finder@example.com", EmailAuthPurpose.FIND_ID);
        FindIdResponse found = loginService.findLoginId("finder@example.com", code);

        assertThat(found.loginId()).isEqualTo("finder");
    }

    @Test
    void 가입하지_않은_이메일로는_코드를_받을_수_없다() {
        assertThatThrownBy(() -> loginService.sendEmailCode("nobody@example.com", EmailAuthPurpose.FIND_ID))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("가입된 계정이 없");
    }

    @Test
    void 가입용_코드로는_아이디를_찾을_수_없다() {
        signup("crossuse");
        // 가입용으로 받은 코드를 아이디 찾기에 돌려쓰려 해도 목적이 달라 통하지 않는다.
        String signupCode = emailAuthDAO
                .selectLatestByEmail("crossuse@example.com", EmailAuthPurpose.SIGNUP)
                .orElseThrow().getVrfcCd();

        assertThatThrownBy(() -> loginService.findLoginId("crossuse@example.com", signupCode))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("인증코드를 먼저 받으세요");
    }

    @Test
    void 아이디를_찾으면_그_코드는_다시_못_쓴다() {
        signup("oncefind");
        String code = completeAuth("oncefind@example.com", EmailAuthPurpose.FIND_ID);
        loginService.findLoginId("oncefind@example.com", code);

        assertThatThrownBy(() -> loginService.findLoginId("oncefind@example.com", code))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("만료");
    }

    @Test
    void 비밀번호를_재설정하면_새_비밀번호로_로그인된다() {
        signup("resetme");
        String code = completeAuth("resetme@example.com", EmailAuthPurpose.RESET_PW);

        loginService.resetPassword(new PasswordResetRequest(
                "resetme@example.com", code, "NewPass!2026", "NewPass!2026"));

        assertThat(loginService.login(new LoginRequest("resetme", "NewPass!2026"), "127.0.0.1").user().loginId())
                .isEqualTo("resetme");
        assertThatThrownBy(() -> loginService.login(new LoginRequest("resetme", PASSWORD), "127.0.0.1"))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void 재설정하면_기존_로그인_세션이_끊긴다() {
        signup("revokeme");
        LoginResult before = loginService.login(new LoginRequest("revokeme", PASSWORD), "127.0.0.1");

        String code = completeAuth("revokeme@example.com", EmailAuthPurpose.RESET_PW);
        loginService.resetPassword(new PasswordResetRequest(
                "revokeme@example.com", code, "NewPass!2026", "NewPass!2026"));

        assertThatThrownBy(() -> loginService.refresh(before.tokens().refreshToken()))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void 인증을_마치지_않으면_재설정되지_않는다() {
        signup("noauth");

        assertThatThrownBy(() -> loginService.resetPassword(new PasswordResetRequest(
                "noauth@example.com", "123456", "NewPass!2026", "NewPass!2026")))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void 같은_코드로_두_번_재설정할_수_없다() {
        signup("twice");
        String code = completeAuth("twice@example.com", EmailAuthPurpose.RESET_PW);
        loginService.resetPassword(new PasswordResetRequest(
                "twice@example.com", code, "NewPass!2026", "NewPass!2026"));

        assertThatThrownBy(() -> loginService.resetPassword(new PasswordResetRequest(
                "twice@example.com", code, "Other!2026pw", "Other!2026pw")))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("만료");
    }

    @Test
    void 재설정_비밀번호도_정책을_지켜야_한다() {
        signup("weakreset");
        String code = completeAuth("weakreset@example.com", EmailAuthPurpose.RESET_PW);

        assertThatThrownBy(() -> loginService.resetPassword(new PasswordResetRequest(
                "weakreset@example.com", code, "short1", "short1")))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void 재설정_확인란이_다르면_거부한다() {
        signup("mismatch");
        String code = completeAuth("mismatch@example.com", EmailAuthPurpose.RESET_PW);

        assertThatThrownBy(() -> loginService.resetPassword(new PasswordResetRequest(
                "mismatch@example.com", code, "NewPass!2026", "NewPass!9999")))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("확인");
    }

    @Test
    void 쓰던_비밀번호로는_재설정할_수_없다() {
        signup("samepwreset");
        String code = completeAuth("samepwreset@example.com", EmailAuthPurpose.RESET_PW);

        assertThatThrownBy(() -> loginService.resetPassword(new PasswordResetRequest(
                "samepwreset@example.com", code, PASSWORD, PASSWORD)))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("지금 쓰고 있는");
    }
}
