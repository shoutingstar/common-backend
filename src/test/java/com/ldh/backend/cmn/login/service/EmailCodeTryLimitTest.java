package com.ldh.backend.cmn.login.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.login.dao.EmailAuthDAO;
import com.ldh.backend.cmn.login.dto.PasswordResetRequest;
import com.ldh.backend.cmn.login.util.EmailAuthPurpose;
import com.ldh.backend.cmn.login.vo.EmailAuthVO;

/**
 * 인증코드를 틀린 횟수가 예외와 함께 되돌아가지 않고 정말 커밋되는지 본다.
 * 테스트 트랜잭션 안에서는 되돌림이 드러나지 않으므로 일부러 @Transactional 을 붙이지 않고, 넣은 것은 직접 지운다.
 */
@SpringBootTest
@ActiveProfiles("h2")
class EmailCodeTryLimitTest {

    private static final String EMAIL = "trylimit@example.com";
    private static final String CODE = "123456";
    private static final String WRONG = "000000";

    @Autowired
    private EgovLoginService loginService;
    @Autowired
    private EmailAuthDAO emailAuthDAO;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @AfterEach
    void cleanUp() {
        jdbcTemplate.update("DELETE FROM cmn_email_auth WHERE email = ?", EMAIL);
    }

    private void insertCode(String purpose) {
        emailAuthDAO.insert(new EmailAuthVO(EMAIL, purpose, CODE, OffsetDateTime.now().plusMinutes(10)));
    }

    private int tryCnt(String purpose) {
        return emailAuthDAO.selectLatestByEmail(EMAIL, purpose).orElseThrow().getTryCnt();
    }

    @Test
    void correctCodeIsRejectedAfterFiveWrongTries() {
        insertCode(EmailAuthPurpose.SIGNUP);

        for (int i = 0; i < 5; i++) {
            assertThatThrownBy(() -> loginService.verifyEmailCode(EMAIL, WRONG, EmailAuthPurpose.SIGNUP))
                    .isInstanceOf(BadRequestException.class);
        }

        assertThat(tryCnt(EmailAuthPurpose.SIGNUP)).isEqualTo(5);
        assertThatThrownBy(() -> loginService.verifyEmailCode(EMAIL, CODE, EmailAuthPurpose.SIGNUP))
                .hasMessageContaining("횟수를 넘었습니다");
    }

    /** 본인이 인증을 마친 뒤라도 재설정·아이디 찾기 API 로 코드를 찍어 볼 수 없어야 한다. */
    @Test
    void countsWrongTriesAfterVerifiedThroughResetAndFindId() {
        insertCode(EmailAuthPurpose.RESET_PW);
        insertCode(EmailAuthPurpose.FIND_ID);
        loginService.verifyEmailCode(EMAIL, CODE, EmailAuthPurpose.RESET_PW);

        for (int i = 0; i < 5; i++) {
            assertThatThrownBy(() -> loginService.resetPassword(
                    new PasswordResetRequest(EMAIL, WRONG, "NewPass!2026", "NewPass!2026")))
                    .hasMessageContaining("일치하지 않습니다");
            assertThatThrownBy(() -> loginService.findLoginId(EMAIL, WRONG))
                    .hasMessageContaining("일치하지 않습니다");
        }

        assertThatThrownBy(() -> loginService.resetPassword(
                new PasswordResetRequest(EMAIL, CODE, "NewPass!2026", "NewPass!2026")))
                .hasMessageContaining("횟수를 넘었습니다");
        assertThatThrownBy(() -> loginService.findLoginId(EMAIL, CODE))
                .hasMessageContaining("횟수를 넘었습니다");
    }

    @Test
    void simultaneousTriesCannotExceedTheLimit() throws Exception {
        insertCode(EmailAuthPurpose.SIGNUP);
        int threads = 8;
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            List<Future<String>> results = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                results.add(pool.submit(() -> {
                    start.await();
                    try {
                        loginService.verifyEmailCode(EMAIL, WRONG, EmailAuthPurpose.SIGNUP);
                        return "통과";
                    } catch (BadRequestException e) {
                        return e.getMessage();
                    }
                }));
            }
            start.countDown();

            int compared = 0;
            for (Future<String> result : results) {
                if (result.get().contains("일치하지 않습니다")) {
                    compared++;
                }
            }
            // 코드를 실제로 맞춰 본 것은 5번뿐이고 나머지는 횟수 초과로 막힌다
            assertThat(compared).isEqualTo(5);
            assertThat(tryCnt(EmailAuthPurpose.SIGNUP)).isEqualTo(5);
        } finally {
            pool.shutdownNow();
        }
    }
}
