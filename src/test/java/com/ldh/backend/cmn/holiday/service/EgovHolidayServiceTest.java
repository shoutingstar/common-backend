package com.ldh.backend.cmn.holiday.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.exception.DuplicateException;
import com.ldh.backend.cmn.exception.ForbiddenException;
import com.ldh.backend.cmn.holiday.dto.HolidayRequest;
import com.ldh.backend.cmn.holiday.dto.HolidayResponse;
import com.ldh.backend.cmn.holiday.dto.HolidaySyncResponse;
import com.ldh.backend.cmn.holiday.dto.PublicHoliday;
import com.ldh.backend.cmn.holiday.util.HolidayCode;
import com.ldh.backend.cmn.login.dao.EmailAuthDAO;
import com.ldh.backend.cmn.login.dto.SignupRequest;
import com.ldh.backend.cmn.login.service.EgovLoginService;
import com.ldh.backend.cmn.login.util.EmailAuthPurpose;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.dto.UserResponse;
import com.ldh.backend.cmn.user.service.EgovUserService;

/**
 * 공휴일 관리 비즈니스 로직 검증.
 *
 * 공공데이터 호출은 가짜로 바꿔 끼운다. 테스트가 네트워크에 기대면
 * 망이 끊긴 자리에서 빨간불이 뜨는데, 그건 코드가 깨진 것이 아니다.
 */
@SpringBootTest
@ActiveProfiles("h2")
@Transactional
class EgovHolidayServiceTest {

    private static final LocalDate YEAR_FROM = LocalDate.of(2027, 1, 1);
    private static final LocalDate YEAR_TO = LocalDate.of(2027, 12, 31);

    @Autowired
    private UserDAO userDAO;

    @Autowired
    private EgovHolidayService holidayService;

    @Autowired
    private EgovUserService userService;

    @Autowired
    private EgovLoginService loginService;

    @Autowired
    private EmailAuthDAO emailAuthDAO;

    @MockitoBean
    private PublicHolidayClient publicHolidayClient;

    private UserResponse signup(String loginId, String userNm) {
        String email = loginId + "@example.com";
        loginService.sendEmailCode(email, EmailAuthPurpose.SIGNUP);
        String code = emailAuthDAO.selectLatestByEmail(email, EmailAuthPurpose.SIGNUP)
                .orElseThrow().getVrfcCd();
        loginService.verifyEmailCode(email, code, EmailAuthPurpose.SIGNUP);
        UserResponse user = loginService.insertUser(new SignupRequest(loginId, userNm, "Passw0rd!", "Passw0rd!",
                email, "010-1234-5678", "", "06236", "서울 강남구 테헤란로 1", "101호", List.of(1L), null, "공통 업무", "USER", null), "127.0.0.1");
        // 관리자가 승인한 뒤의 계정으로 만들어 준다
        userDAO.updateApproved(user.userId(), "USER");
        return user;
    }

    private Long admin(String loginId) {
        Long userId = signup(loginId, "관리자").userId();
        userDAO.updateAuthority(userId, "ADMIN");
        return userId;
    }

    @Test
    void 회사가_정한_휴일을_등록하면_달력에_나온다() {
        Long adminId = admin("hldy1");

        HolidayResponse created = holidayService.insertHoliday(adminId, new HolidayRequest(
                LocalDate.of(2027, 5, 18), "창립기념일", HolidayCode.SE_COMPANY, "회사 창립일", null));

        assertThat(created.hldySeCd()).isEqualTo(HolidayCode.SE_COMPANY);
        assertThat(created.hldySeNm()).isEqualTo("회사지정휴일");
        assertThat(created.srcSeNm()).isEqualTo("직접등록");

        assertThat(holidayService.selectHolidays(YEAR_FROM, YEAR_TO))
                .extracting(HolidayResponse::hldyNm).contains("창립기념일");
    }

    @Test
    void 휴일구분을_고르지_않으면_회사지정휴일로_둔다() {
        Long adminId = admin("hldy2");

        HolidayResponse created = holidayService.insertHoliday(adminId, new HolidayRequest(
                LocalDate.of(2027, 5, 19), "단체 휴무", null, null, null));

        assertThat(created.hldySeCd()).isEqualTo(HolidayCode.SE_COMPANY);
    }

    @Test
    void 일반사용자는_휴일을_등록하거나_고치거나_지울_수_없다() {
        Long adminId = admin("hldy3");
        Long userId = signup("hldy4", "홍길동").userId();
        Long hldyId = holidayService.insertHoliday(adminId, new HolidayRequest(
                LocalDate.of(2027, 5, 20), "창립기념일", HolidayCode.SE_COMPANY, null, null)).hldyId();

        HolidayRequest request = new HolidayRequest(
                LocalDate.of(2027, 5, 20), "마음대로", HolidayCode.SE_COMPANY, null, null);

        assertThatThrownBy(() -> holidayService.insertHoliday(userId, request))
                .isInstanceOf(ForbiddenException.class);
        assertThatThrownBy(() -> holidayService.updateHoliday(userId, hldyId, request))
                .isInstanceOf(ForbiddenException.class);
        assertThatThrownBy(() -> holidayService.deleteHoliday(userId, hldyId))
                .isInstanceOf(ForbiddenException.class);
        assertThatThrownBy(() -> holidayService.syncHolidays(userId, 2027))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void 일반사용자도_달력에_쓸_휴일은_조회할_수_있다() {
        Long adminId = admin("hldy5");
        holidayService.insertHoliday(adminId, new HolidayRequest(
                LocalDate.of(2027, 5, 21), "창립기념일", HolidayCode.SE_COMPANY, null, null));

        // 조회에는 사용자 번호가 필요 없다. 쉬는 날은 누구에게나 쉬는 날이다.
        assertThat(holidayService.selectHolidays(YEAR_FROM, YEAR_TO))
                .extracting(HolidayResponse::hldyNm).contains("창립기념일");
    }

    @Test
    void 관리_화면_조회는_관리자만_할_수_있다() {
        Long userId = signup("hldy6", "홍길동").userId();

        assertThatThrownBy(() -> holidayService.selectHolidaysForManage(userId, YEAR_FROM, YEAR_TO))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void 같은_날_같은_이름은_두_번_등록되지_않는다() {
        Long adminId = admin("hldy7");
        HolidayRequest request = new HolidayRequest(
                LocalDate.of(2027, 5, 22), "창립기념일", HolidayCode.SE_COMPANY, null, null);
        holidayService.insertHoliday(adminId, request);

        assertThatThrownBy(() -> holidayService.insertHoliday(adminId, request))
                .isInstanceOf(DuplicateException.class);
    }

    @Test
    void 같은_날에_이름이_다른_휴일은_함께_둘_수_있다() {
        Long adminId = admin("hldy8");
        // 2025-05-05 처럼 어린이날과 부처님오신날이 겹치는 해가 실제로 있다.
        holidayService.insertHoliday(adminId, new HolidayRequest(
                LocalDate.of(2027, 5, 5), "어린이날", HolidayCode.SE_STATUTORY, null, null));
        holidayService.insertHoliday(adminId, new HolidayRequest(
                LocalDate.of(2027, 5, 5), "부처님오신날", HolidayCode.SE_STATUTORY, null, null));

        assertThat(holidayService.selectHolidays(LocalDate.of(2027, 5, 5), LocalDate.of(2027, 5, 5)))
                .hasSize(2);
    }

    @Test
    void 꺼_둔_휴일은_달력에_나오지_않지만_관리_화면에는_남는다() {
        Long adminId = admin("hldy9");
        holidayService.insertHoliday(adminId, new HolidayRequest(
                LocalDate.of(2027, 5, 23), "올해는 쉬지 않음", HolidayCode.SE_COMPANY, null, "N"));

        assertThat(holidayService.selectHolidays(YEAR_FROM, YEAR_TO))
                .extracting(HolidayResponse::hldyNm).doesNotContain("올해는 쉬지 않음");
        assertThat(holidayService.selectHolidaysForManage(adminId, YEAR_FROM, YEAR_TO))
                .extracting(HolidayResponse::hldyNm).contains("올해는 쉬지 않음");
    }

    @Test
    void 공공데이터를_동기화하면_법정공휴일이_들어온다() {
        Long adminId = admin("hldy10");
        given(publicHolidayClient.fetch(2027)).willReturn(List.of(
                new PublicHoliday(LocalDate.of(2027, 1, 1), "1월1일"),
                new PublicHoliday(LocalDate.of(2027, 2, 6), "설날"),
                new PublicHoliday(LocalDate.of(2027, 3, 1), "삼일절")));

        HolidaySyncResponse result = holidayService.syncHolidays(adminId, 2027);

        assertThat(result.fetched()).isEqualTo(3);
        assertThat(result.savedRows()).isEqualTo(3);
        assertThat(holidayService.selectHolidays(YEAR_FROM, YEAR_TO))
                .extracting(HolidayResponse::hldyNm).contains("설날", "삼일절");
        assertThat(holidayService.selectHolidays(YEAR_FROM, YEAR_TO))
                .filteredOn(h -> "설날".equals(h.hldyNm()))
                .allMatch(h -> HolidayCode.SE_STATUTORY.equals(h.hldySeCd())
                        && HolidayCode.SRC_API.equals(h.srcSeCd()));
    }

    @Test
    void 두_번_동기화해도_같은_휴일이_겹쳐_쌓이지_않는다() {
        Long adminId = admin("hldy11");
        given(publicHolidayClient.fetch(2027)).willReturn(List.of(
                new PublicHoliday(LocalDate.of(2027, 3, 1), "삼일절")));

        holidayService.syncHolidays(adminId, 2027);
        HolidaySyncResponse second = holidayService.syncHolidays(adminId, 2027);

        assertThat(second.fetched()).isEqualTo(1);
        assertThat(second.savedRows()).isZero();
        assertThat(holidayService.selectHolidays(LocalDate.of(2027, 3, 1), LocalDate.of(2027, 3, 1)))
                .hasSize(1);
    }

    @Test
    void 동기화는_회사가_직접_넣은_휴일을_건드리지_않는다() {
        Long adminId = admin("hldy12");
        holidayService.insertHoliday(adminId, new HolidayRequest(
                LocalDate.of(2027, 5, 18), "창립기념일", HolidayCode.SE_COMPANY, "회사 창립일", null));
        given(publicHolidayClient.fetch(2027)).willReturn(List.of(
                new PublicHoliday(LocalDate.of(2027, 3, 1), "삼일절")));

        holidayService.syncHolidays(adminId, 2027);

        assertThat(holidayService.selectHolidays(YEAR_FROM, YEAR_TO))
                .filteredOn(h -> "창립기념일".equals(h.hldyNm()))
                .allMatch(h -> HolidayCode.SE_COMPANY.equals(h.hldySeCd())
                        && HolidayCode.SRC_MANUAL.equals(h.srcSeCd()));
    }

    @Test
    void 임시공휴일은_법정공휴일과_구분해서_담는다() {
        Long adminId = admin("hldy13");
        given(publicHolidayClient.fetch(2027)).willReturn(List.of(
                new PublicHoliday(LocalDate.of(2027, 10, 4), "임시공휴일")));

        holidayService.syncHolidays(adminId, 2027);

        assertThat(holidayService.selectHolidays(YEAR_FROM, YEAR_TO))
                .filteredOn(h -> "임시공휴일".equals(h.hldyNm()))
                .allMatch(h -> HolidayCode.SE_TEMPORARY.equals(h.hldySeCd()));
    }

    @Test
    void 엉뚱한_연도는_동기화하지_않는다() {
        Long adminId = admin("hldy14");

        assertThatThrownBy(() -> holidayService.syncHolidays(adminId, 1899))
                .isInstanceOf(com.ldh.backend.cmn.exception.BadRequestException.class);
    }

    @Test
    void 휴일을_지우면_달력에서_사라진다() {
        Long adminId = admin("hldy15");
        Long hldyId = holidayService.insertHoliday(adminId, new HolidayRequest(
                LocalDate.of(2027, 5, 25), "지울 휴일", HolidayCode.SE_COMPANY, null, null)).hldyId();

        holidayService.deleteHoliday(adminId, hldyId);

        assertThat(holidayService.selectHolidays(YEAR_FROM, YEAR_TO))
                .extracting(HolidayResponse::hldyNm).doesNotContain("지울 휴일");
    }
}
