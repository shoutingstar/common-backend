package com.ldh.backend.cmn.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.exception.UnauthorizedException;
import com.ldh.backend.cmn.login.dao.EmailAuthDAO;
import com.ldh.backend.cmn.login.dto.LoginRequest;
import com.ldh.backend.cmn.login.dto.LoginResult;
import com.ldh.backend.cmn.login.dto.SignupRequest;
import com.ldh.backend.cmn.login.service.EgovLoginService;
import com.ldh.backend.cmn.login.util.EmailAuthPurpose;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.dto.MyProfileResponse;
import com.ldh.backend.cmn.user.dto.PasswordChangeRequest;
import com.ldh.backend.cmn.user.dto.ProfileUpdateRequest;
import com.ldh.backend.cmn.user.dto.UserResponse;
import com.ldh.backend.cmn.util.ImageStore.StoredImage;

/** 마이페이지(내 정보 수정·비밀번호 변경·프로필 사진)를 인메모리 H2 로 확인한다. */
@SpringBootTest
@ActiveProfiles("h2")
@Transactional
// 사진은 테스트용 임시 폴더에 쓴다. 실제 업로드 폴더를 건드리지 않게 하려는 것이다.
@TestPropertySource(properties = "app.upload.root=${java.io.tmpdir}/ldh-profile-test")
class EgovUserServiceTest {

    private static final String PASSWORD = "password1234";

    @Autowired
    private UserDAO userDAO;

    @Autowired
    private EgovUserService userService;

    @Autowired
    private EgovLoginService loginService;

    @Autowired
    private EmailAuthDAO emailAuthDAO;

    /** 이메일 인증까지 마치고 가입시킨다. */
    private UserResponse signup(String loginId) {
        String email = loginId + "@example.com";
        loginService.sendEmailCode(email, EmailAuthPurpose.SIGNUP);
        String code = emailAuthDAO.selectLatestByEmail(email, EmailAuthPurpose.SIGNUP)
                .orElseThrow().getVrfcCd();
        loginService.verifyEmailCode(email, code, EmailAuthPurpose.SIGNUP);

        UserResponse user = loginService.insertUser(new SignupRequest(loginId, "홍길동", PASSWORD, PASSWORD, email,
                "010-1234-5678", "", "06236", "서울 강남구 테헤란로 1", "101호", List.of(1L), null, "공통 업무", "USER", null), "127.0.0.1");
        // 관리자가 승인한 뒤의 계정으로 만들어 준다
        userDAO.updateApproved(user.userId(), "USER");
        return user;
    }

    private ProfileUpdateRequest profileRequest(String userNm, String telNo) {
        return new ProfileUpdateRequest(userNm, "010-9999-8888", telNo,
                "13529", "경기 성남시 분당구 판교역로 235", "2층");
    }

    /** 1x1 PNG. 시그니처가 진짜 PNG 라서 통과해야 한다. */
    private static byte[] onePixelPng() {
        return new byte[] {
                (byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A,
                0, 0, 0, 13, 'I', 'H', 'D', 'R',
                0, 0, 0, 1, 0, 0, 0, 1, 8, 6, 0, 0, 0,
                (byte) 0x1F, (byte) 0x15, (byte) 0xC4, (byte) 0x89
        };
    }

    // ---------- 내 정보 ----------

    @Test
    void 내_정보를_고치면_저장된다() {
        UserResponse user = signup("profile1");

        MyProfileResponse updated =
                userService.updateMyProfile(user.userId(), profileRequest("김철수", "02-123-4567"));

        assertThat(updated.userNm()).isEqualTo("김철수");
        assertThat(updated.mobileNo()).isEqualTo("010-9999-8888");
        assertThat(updated.telNo()).isEqualTo("02-123-4567");
        assertThat(updated.addr()).isEqualTo("경기 성남시 분당구 판교역로 235");
        assertThat(updated.addrDetail()).isEqualTo("2층");

        // 다시 읽어도 그대로여야 한다.
        assertThat(userService.selectMyProfile(user.userId()).userNm()).isEqualTo("김철수");
    }

    @Test
    void 아이디와_이메일은_마이페이지에서_바뀌지_않는다() {
        UserResponse user = signup("profile2");

        MyProfileResponse updated =
                userService.updateMyProfile(user.userId(), profileRequest("김철수", ""));

        assertThat(updated.loginId()).isEqualTo("profile2");
        assertThat(updated.email()).isEqualTo("profile2@example.com");
    }

    @Test
    void 집전화를_비우면_빈_문자열이_아니라_NULL_로_둔다() {
        UserResponse user = signup("profile3");

        MyProfileResponse updated =
                userService.updateMyProfile(user.userId(), profileRequest("홍길동", ""));

        assertThat(updated.telNo()).isNull();
    }

    // ---------- 비밀번호 변경 ----------

    @Test
    void 비밀번호를_바꾸면_새_비밀번호로_로그인된다() {
        UserResponse user = signup("pwchange1");

        userService.changePassword(user.userId(),
                new PasswordChangeRequest(PASSWORD, "NewPass!2026", "NewPass!2026"));

        assertThat(loginService.login(new LoginRequest("pwchange1", "NewPass!2026"), "127.0.0.1").user().loginId())
                .isEqualTo("pwchange1");
        assertThatThrownBy(() -> loginService.login(new LoginRequest("pwchange1", PASSWORD), "127.0.0.1"))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void 기존_비밀번호가_틀리면_바꿀_수_없다() {
        UserResponse user = signup("pwchange2");

        assertThatThrownBy(() -> userService.changePassword(user.userId(),
                new PasswordChangeRequest("wrongpassword1", "NewPass!2026", "NewPass!2026")))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("기존 비밀번호");
    }

    @Test
    void 비밀번호를_바꾸면_기존_로그인_세션이_끊긴다() {
        UserResponse user = signup("pwchange3");
        LoginResult before = loginService.login(new LoginRequest("pwchange3", PASSWORD), "127.0.0.1");

        userService.changePassword(user.userId(),
                new PasswordChangeRequest(PASSWORD, "NewPass!2026", "NewPass!2026"));

        assertThatThrownBy(() -> loginService.refresh(before.tokens().refreshToken()))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void 새_비밀번호_확인이_다르면_거부한다() {
        UserResponse user = signup("pwchange4");

        assertThatThrownBy(() -> userService.changePassword(user.userId(),
                new PasswordChangeRequest(PASSWORD, "NewPass!2026", "NewPass!2027")))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("확인");
    }

    @Test
    void 새_비밀번호도_정책을_지켜야_한다() {
        UserResponse user = signup("pwchange5");

        // 영문+숫자 2종류라서 10자 미만이면 막힌다.
        assertThatThrownBy(() -> userService.changePassword(user.userId(),
                new PasswordChangeRequest(PASSWORD, "pass1234", "pass1234")))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void 쓰던_비밀번호로는_바꿀_수_없다() {
        UserResponse user = signup("pwchange6");

        assertThatThrownBy(() -> userService.changePassword(user.userId(),
                new PasswordChangeRequest(PASSWORD, PASSWORD, PASSWORD)))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("지금 쓰고 있는");
    }

    @Test
    void 비밀번호에_아이디를_넣을_수_없다() {
        UserResponse user = signup("pwchange7");

        assertThatThrownBy(() -> userService.changePassword(user.userId(),
                new PasswordChangeRequest(PASSWORD, "pwchange7!A2", "pwchange7!A2")))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("아이디");
    }

    // ---------- 프로필 사진 ----------

    @Test
    void 프로필_사진을_올리면_저장되고_다시_읽힌다() {
        UserResponse user = signup("image1");
        assertThat(userService.selectMyProfile(user.userId()).hasProfileImage()).isFalse();

        byte[] png = onePixelPng();
        MyProfileResponse updated = userService.updateProfileImage(user.userId(),
                new MockMultipartFile("file", "me.png", "image/png", png));

        assertThat(updated.hasProfileImage()).isTrue();

        StoredImage stored = userService.selectProfileImage(user.userId());
        assertThat(stored).isNotNull();
        assertThat(stored.contentType()).isEqualTo("image/png");
        assertThat(stored.bytes()).isEqualTo(png);
    }

    @Test
    void 그림이_아닌_파일은_확장자를_속여도_막는다() {
        UserResponse user = signup("image2");

        // 파일명과 Content-Type 은 PNG 라고 우기지만 내용은 HTML 이다.
        // 그대로 받아 같은 출처로 내려주면 XSS 가 되므로 내용으로 걸러야 한다.
        byte[] html = "<html><script>alert(1)</script></html>".getBytes();

        assertThatThrownBy(() -> userService.updateProfileImage(user.userId(),
                new MockMultipartFile("file", "me.png", "image/png", html)))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("그림만");
    }

    @Test
    void SVG_는_받지_않는다() {
        UserResponse user = signup("image3");

        // SVG 안에는 스크립트를 넣을 수 있어 일부러 뺀 형식이다.
        byte[] svg = "<svg xmlns=\"http://www.w3.org/2000/svg\"><script/></svg>".getBytes();

        assertThatThrownBy(() -> userService.updateProfileImage(user.userId(),
                new MockMultipartFile("file", "me.svg", "image/svg+xml", svg)))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void 빈_파일은_막는다() {
        UserResponse user = signup("image4");

        assertThatThrownBy(() -> userService.updateProfileImage(user.userId(),
                new MockMultipartFile("file", "me.png", "image/png", new byte[0])))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void 사진을_바꾸면_옛_사진은_남지_않는다() {
        UserResponse user = signup("image5");

        userService.updateProfileImage(user.userId(),
                new MockMultipartFile("file", "a.png", "image/png", onePixelPng()));
        StoredImage first = userService.selectProfileImage(user.userId());

        // GIF 로 바꿔 올린다. 형식까지 바뀌므로 갈아끼운 것이 분명히 보인다.
        byte[] gif = "GIF89a".getBytes();
        userService.updateProfileImage(user.userId(),
                new MockMultipartFile("file", "b.gif", "image/gif", gif));

        StoredImage second = userService.selectProfileImage(user.userId());
        assertThat(second.contentType()).isEqualTo("image/gif");
        assertThat(second.bytes()).isNotEqualTo(first.bytes());
    }

    @Test
    void 사진이_없으면_null_을_준다() {
        UserResponse user = signup("image6");
        assertThat(userService.selectProfileImage(user.userId())).isNull();
    }
}
