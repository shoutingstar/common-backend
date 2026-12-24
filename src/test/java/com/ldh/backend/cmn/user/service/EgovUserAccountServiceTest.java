package com.ldh.backend.cmn.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.OffsetDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.dept.dto.DeptRequest;
import com.ldh.backend.cmn.dept.service.EgovDeptService;
import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.exception.UnauthorizedException;
import com.ldh.backend.cmn.jbps.dto.JbpsRequest;
import com.ldh.backend.cmn.jbps.service.EgovJbpsService;
import com.ldh.backend.cmn.login.dto.LoginRequest;
import com.ldh.backend.cmn.login.dto.LoginResult;
import com.ldh.backend.cmn.login.service.EgovLoginService;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.dto.UserAccountPageResponse;
import com.ldh.backend.cmn.user.dto.UserAccountRequest;
import com.ldh.backend.cmn.user.dto.UserAccountResponse;
import com.ldh.backend.cmn.user.dto.UserAccountSearchRequest;
import com.ldh.backend.cmn.user.util.AccountStatusCode;
import com.ldh.backend.cmn.user.vo.UserVO;

/** 사용자 계정 관리(조회 조건·수정·자동 잠금)를 인메모리 H2 로 확인한다. */
@SpringBootTest
@ActiveProfiles("h2")
@Transactional
class EgovUserAccountServiceTest {

    private static final String PASSWORD = "password1234";
    private static final String IP = "127.0.0.1";
    private static final Long OTHER_ADMIN = -1L;

    @Autowired
    private EgovUserService userService;
    @Autowired
    private EgovLoginService loginService;
    @Autowired
    private EgovJbpsService jbpsService;
    @Autowired
    private EgovDeptService deptService;
    @Autowired
    private UserDAO userDAO;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Long insertUser(String loginId, String authCd) {
        UserVO user = new UserVO();
        user.setLoginId(loginId);
        user.setUserNm("계정테스터");
        user.setPassword(passwordEncoder.encode(PASSWORD));
        user.setEmail(loginId + "@example.com");
        user.setAuthCd(authCd);
        user.setEmailVrfcYn("Y");
        userDAO.insert(user);
        return user.getUserId();
    }

    private UserAccountRequest status(String sttsCd) {
        return new UserAccountRequest("USER", null, null, sttsCd, null, null, "검증");
    }

    private List<String> search(String authCd, String sttsCd, String loginId) {
        return userService.selectAccountList(new UserAccountSearchRequest(authCd, sttsCd, loginId, 1, 200))
                .content().stream().map(UserAccountResponse::loginId).toList();
    }

    private void failLogin(String loginId, int times) {
        for (int i = 0; i < times; i++) {
            assertThatThrownBy(() -> loginService.login(new LoginRequest(loginId, "wrong-pass"), IP))
                    .isInstanceOf(UnauthorizedException.class);
        }
    }

    @Test
    void newUserIsNormalWithoutChangeDate() {
        Long userId = insertUser("acnt_new", "USER");

        UserVO user = userDAO.selectById(userId).orElseThrow();
        assertThat(user.getAcntSttsCd()).isEqualTo(AccountStatusCode.NORMAL);
        assertThat(user.getSttsChgDt()).isNull();
        assertThat(user.isActive()).isTrue();
    }

    @Test
    void searchesByAuthorityStatusAndLoginId() {
        insertUser("srch_admin", "ADMIN");
        Long suspended = insertUser("srch_user", "USER");
        insertUser("srchXuser", "USER");
        userService.updateAccount(OTHER_ADMIN, suspended, status(AccountStatusCode.SUSPENDED), IP);

        assertThat(search("ADMIN", null, "srch")).containsExactly("srch_admin");
        assertThat(search(null, AccountStatusCode.SUSPENDED, "srch")).containsExactly("srch_user");
        assertThat(search("", "", "SRCH")).containsExactly("srch_admin", "srch_user", "srchXuser");
        // '_' 는 LIKE 의 아무 글자가 아니라 글자 그대로 찾는다
        assertThat(search(null, null, "srch_u")).containsExactly("srch_user");
        assertThat(search(null, null, "%")).isEmpty();
    }

    @Test
    void pagesTheList() {
        insertUser("paging1", "USER");
        insertUser("paging2", "USER");
        insertUser("paging3", "USER");

        UserAccountPageResponse second = userService.selectAccountList(
                new UserAccountSearchRequest(null, null, "paging", 2, 2));

        assertThat(second.totalCount()).isEqualTo(3);
        assertThat(second.totalPages()).isEqualTo(2);
        assertThat(second.content()).extracting(UserAccountResponse::loginId).containsExactly("paging3");
    }

    @Test
    void updatesAuthorityPositionDeptAndStatusTogether() {
        Long userId = insertUser("acnt_all", "USER");
        Long jbpsId = jbpsService.insertJbps(new JbpsRequest("T_MGR", "과장", null, 1, "Y")).jbpsId();
        Long deptId = deptService.insertDept(new DeptRequest("T_DEV", "개발팀", null, 1, "Y")).deptId();

        UserAccountResponse saved = userService.updateAccount(insertUser("acnt_boss", "ADMIN"), userId,
                new UserAccountRequest("ADMIN", jbpsId, deptId, AccountStatusCode.SUSPENDED, null, null, "검증"), IP);

        assertThat(saved.authCd()).isEqualTo("ADMIN");
        assertThat(saved.authNm()).isNotBlank();
        assertThat(saved.jbpsNm()).isEqualTo("과장");
        assertThat(saved.deptNm()).isEqualTo("개발팀");
        assertThat(saved.acntSttsNm()).isEqualTo("정지");
        assertThat(saved.sttsChgDt()).isNotNull();
        // 정지된 관리자는 남은 토큰으로도 관리 API 를 쓸 수 없다
        assertThat(userService.isAdmin(userId)).isFalse();
    }

    @Test
    void changeDateMovesOnlyWhenStatusChanges() {
        Long userId = insertUser("acnt_date", "USER");

        assertThat(userService.updateAccount(OTHER_ADMIN, userId,
                status(AccountStatusCode.NORMAL), IP).sttsChgDt()).isNull();

        userService.updateAccount(OTHER_ADMIN, userId, status(AccountStatusCode.SUSPENDED), IP);
        OffsetDateTime old = OffsetDateTime.parse("2020-01-01T00:00:00Z");
        jdbcTemplate.update("UPDATE cmn_user SET stts_chg_dt = ? WHERE user_id = ?", old, userId);

        assertThat(userService.updateAccount(OTHER_ADMIN, userId,
                status(AccountStatusCode.SUSPENDED), IP).sttsChgDt()).isEqualTo(old);
        assertThat(userService.updateAccount(OTHER_ADMIN, userId,
                status(AccountStatusCode.NORMAL), IP).sttsChgDt()).isAfter(old);
    }

    @Test
    void suspendingCutsExistingLogin() {
        Long userId = insertUser("acnt_cut", "USER");
        LoginResult login = loginService.login(new LoginRequest("acnt_cut", PASSWORD), IP);

        userService.updateAccount(OTHER_ADMIN, userId, status(AccountStatusCode.SUSPENDED), IP);

        assertThatThrownBy(() -> loginService.refresh(login.tokens().refreshToken()))
                .isInstanceOf(UnauthorizedException.class);
        assertThatThrownBy(() -> loginService.login(new LoginRequest("acnt_cut", PASSWORD), IP))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("사용할 수 없는 계정");
    }

    @Test
    void adminCannotChangeOwnAuthorityOrStatus() {
        Long adminId = insertUser("acnt_self", "ADMIN");
        Long deptId = deptService.insertDept(new DeptRequest("T_SELF", "본인팀", null, 1, "Y")).deptId();

        assertThatThrownBy(() -> userService.updateAccount(adminId, adminId,
                new UserAccountRequest("USER", null, null, AccountStatusCode.NORMAL, null, null, "검증"), IP))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> userService.updateAccount(adminId, adminId,
                new UserAccountRequest("ADMIN", null, null, AccountStatusCode.SUSPENDED, null, null, "검증"), IP))
                .isInstanceOf(BadRequestException.class);
        // 직위·부서는 본인 것도 바꿀 수 있다
        assertThat(userService.updateAccount(adminId, adminId,
                new UserAccountRequest("ADMIN", null, deptId, AccountStatusCode.NORMAL, null, null, "검증"), IP).deptNm())
                .isEqualTo("본인팀");
    }

    @Test
    void rejectsUnknownValues() {
        Long userId = insertUser("acnt_bad", "USER");

        assertThatThrownBy(() -> userService.updateAccount(OTHER_ADMIN, userId, status("99"), IP))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> userService.updateAccount(OTHER_ADMIN, userId,
                new UserAccountRequest("NOPE", null, null, AccountStatusCode.NORMAL, null, null, "검증"), IP))
                .isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> userService.updateAccount(OTHER_ADMIN, userId,
                new UserAccountRequest("USER", 999_999L, null, AccountStatusCode.NORMAL, null, null, "검증"), IP))
                .isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> userService.updateAccount(OTHER_ADMIN, userId,
                new UserAccountRequest("USER", null, 999_999L, AccountStatusCode.NORMAL, null, null, "검증"), IP))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void successfulLoginResetsFailCount() {
        Long userId = insertUser("acnt_reset", "USER");

        failLogin("acnt_reset", 4);
        loginService.login(new LoginRequest("acnt_reset", PASSWORD), IP);
        failLogin("acnt_reset", 4);

        assertThat(userDAO.selectById(userId).orElseThrow().getAcntSttsCd())
                .isEqualTo(AccountStatusCode.NORMAL);
    }

    /**
     * 실패 횟수가 예외와 함께 되돌아가지 않고 정말 커밋되는지 본다.
     * 테스트 트랜잭션 안에서는 되돌림이 드러나지 않으므로 밖에서 돌리고 넣은 것은 직접 지운다.
     */
    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void locksAfterFiveFailuresAndAdminUnlocks() {
        Long userId = insertUser("acnt_lock", "USER");
        try {
            failLogin("acnt_lock", 4);
            assertThat(userDAO.selectById(userId).orElseThrow().getAcntSttsCd())
                    .isEqualTo(AccountStatusCode.NORMAL);

            failLogin("acnt_lock", 1);
            UserVO locked = userDAO.selectById(userId).orElseThrow();
            assertThat(locked.getAcntSttsCd()).isEqualTo(AccountStatusCode.LOCKED);
            assertThat(locked.getSttsChgDt()).isNotNull();

            // 잠긴 뒤에는 맞는 비밀번호로도 못 들어가고, 또 틀려도 상태변경일이 밀리지 않는다
            assertThatThrownBy(() -> loginService.login(new LoginRequest("acnt_lock", PASSWORD), IP))
                    .hasMessageContaining("잠긴 계정");
            failLogin("acnt_lock", 1);
            assertThat(userDAO.selectById(userId).orElseThrow().getSttsChgDt())
                    .isEqualTo(locked.getSttsChgDt());

            userService.updateAccount(OTHER_ADMIN, userId, status(AccountStatusCode.NORMAL), IP);
            // 풀어 준 직후 한 번 틀렸다고 다시 잠기면 안 된다
            failLogin("acnt_lock", 1);
            assertThat(loginService.login(new LoginRequest("acnt_lock", PASSWORD), IP).user().loginId())
                    .isEqualTo("acnt_lock");
        } finally {
            jdbcTemplate.update("DELETE FROM cmn_auth_token WHERE user_id = ?", userId);
            jdbcTemplate.update("DELETE FROM cmn_access_hist WHERE login_id = 'acnt_lock'");
            jdbcTemplate.update("DELETE FROM cmn_user WHERE user_id = ?", userId);
        }
    }
}
