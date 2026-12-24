package com.ldh.backend.cmn.schedule.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.exception.ForbiddenException;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.login.dao.EmailAuthDAO;
import com.ldh.backend.cmn.login.dto.SignupRequest;
import com.ldh.backend.cmn.login.service.EgovLoginService;
import com.ldh.backend.cmn.login.util.EmailAuthPurpose;
import com.ldh.backend.cmn.schedule.dto.ScheduleRequest;
import com.ldh.backend.cmn.schedule.dto.ScheduleResponse;
import com.ldh.backend.cmn.schedule.util.ScheduleCode;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.dto.UserResponse;
import com.ldh.backend.cmn.user.service.EgovUserService;

/** 일정 관리 비즈니스 로직 검증. 남의 일정에 닿지 않는지를 중심으로 본다. */
@SpringBootTest
@ActiveProfiles("h2")
@Transactional
class EgovScheduleServiceTest {

    private static final LocalDate MONTH_FROM = LocalDate.of(2027, 3, 1);
    private static final LocalDate MONTH_TO = LocalDate.of(2027, 3, 31);

    @Autowired
    private UserDAO userDAO;

    @Autowired
    private EgovScheduleService scheduleService;

    @Autowired
    private EgovUserService userService;

    @Autowired
    private EgovLoginService loginService;

    @Autowired
    private EmailAuthDAO emailAuthDAO;

    /** 이메일 인증까지 마치고 가입시킨다. 인증코드는 개발용 구현이 로그로만 내보내므로 DB 에서 읽는다. */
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

    private ScheduleRequest personal(String name, LocalDate bgnDe, LocalDate endDe) {
        return new ScheduleRequest(ScheduleCode.SE_PERSONAL, name, null, null,
                bgnDe, endDe, null, null, "Y", null);
    }

    @Test
    void 내_일정을_등록하면_달력에_나온다() {
        Long userId = signup("schdl1", "홍길동").userId();

        ScheduleResponse created = scheduleService.insertSchedule(userId,
                new ScheduleRequest(ScheduleCode.SE_PERSONAL, "팀 회의", "주간 보고", "3층 회의실",
                        LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 10), "10:00", "11:00", "N", null));

        assertThat(created.schdlId()).isNotNull();
        assertThat(created.userId()).isEqualTo(userId);
        assertThat(created.schdlSeNm()).isEqualTo("개인일정");
        assertThat(created.mine()).isTrue();
        assertThat(created.editable()).isTrue();

        List<ScheduleResponse> month = scheduleService.selectSchedules(userId, MONTH_FROM, MONTH_TO);
        assertThat(month).extracting(ScheduleResponse::schdlNm).contains("팀 회의");
    }

    @Test
    void 남의_개인일정은_달력에_나오지_않는다() {
        Long mine = signup("schdl2", "홍길동").userId();
        Long other = signup("schdl3", "김철수").userId();
        scheduleService.insertSchedule(other,
                personal("남의 휴가", LocalDate.of(2027, 3, 12), LocalDate.of(2027, 3, 12)));

        List<ScheduleResponse> month = scheduleService.selectSchedules(mine, MONTH_FROM, MONTH_TO);

        assertThat(month).extracting(ScheduleResponse::schdlNm).doesNotContain("남의 휴가");
    }

    @Test
    void 남의_개인일정은_번호를_알아도_찾을_수_없다고_답한다() {
        Long mine = signup("schdl4", "홍길동").userId();
        Long other = signup("schdl5", "김철수").userId();
        Long schdlId = scheduleService.insertSchedule(other,
                personal("남의 휴가", LocalDate.of(2027, 3, 12), LocalDate.of(2027, 3, 12))).schdlId();

        // 403 을 주면 그 번호의 일정이 있다는 사실까지 알려 주는 셈이라 404 로 막는다.
        assertThatThrownBy(() -> scheduleService.selectSchedule(mine, schdlId))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void 남의_개인일정은_고치거나_지울_수_없다() {
        Long mine = signup("schdl6", "홍길동").userId();
        Long other = signup("schdl7", "김철수").userId();
        Long schdlId = scheduleService.insertSchedule(other,
                personal("남의 휴가", LocalDate.of(2027, 3, 12), LocalDate.of(2027, 3, 12))).schdlId();

        assertThatThrownBy(() -> scheduleService.updateSchedule(mine, schdlId,
                personal("바꿔치기", LocalDate.of(2027, 3, 12), LocalDate.of(2027, 3, 12))))
                .isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> scheduleService.deleteSchedule(mine, schdlId))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void 전사공용일정은_모두에게_보인다() {
        Long adminId = admin("schdl8");
        Long userId = signup("schdl9", "홍길동").userId();
        scheduleService.insertSchedule(adminId,
                new ScheduleRequest(ScheduleCode.SE_COMPANY, "창립기념행사", null, null,
                        LocalDate.of(2027, 3, 20), LocalDate.of(2027, 3, 20), null, null, "Y", null));

        List<ScheduleResponse> month = scheduleService.selectSchedules(userId, MONTH_FROM, MONTH_TO);

        assertThat(month).extracting(ScheduleResponse::schdlNm).contains("창립기념행사");
        assertThat(month).filteredOn(s -> "창립기념행사".equals(s.schdlNm()))
                .allMatch(s -> !s.mine() && !s.editable());
    }

    @Test
    void 전사공용일정은_일반사용자가_등록할_수_없다() {
        Long userId = signup("schdl10", "홍길동").userId();

        assertThatThrownBy(() -> scheduleService.insertSchedule(userId,
                new ScheduleRequest(ScheduleCode.SE_COMPANY, "몰래 공지", null, null,
                        LocalDate.of(2027, 3, 20), LocalDate.of(2027, 3, 20), null, null, "Y", null)))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void 전사공용일정은_관리자만_고칠_수_있다() {
        Long adminId = admin("schdl11");
        Long userId = signup("schdl12", "홍길동").userId();
        Long schdlId = scheduleService.insertSchedule(adminId,
                new ScheduleRequest(ScheduleCode.SE_COMPANY, "전사 교육", null, null,
                        LocalDate.of(2027, 3, 20), LocalDate.of(2027, 3, 20), null, null, "Y", null)).schdlId();

        assertThatThrownBy(() -> scheduleService.updateSchedule(userId, schdlId,
                new ScheduleRequest(ScheduleCode.SE_COMPANY, "바꿔치기", null, null,
                        LocalDate.of(2027, 3, 20), LocalDate.of(2027, 3, 20), null, null, "Y", null)))
                .isInstanceOf(ForbiddenException.class);

        ScheduleResponse updated = scheduleService.updateSchedule(adminId, schdlId,
                new ScheduleRequest(ScheduleCode.SE_COMPANY, "전사 교육(변경)", null, null,
                        LocalDate.of(2027, 3, 21), LocalDate.of(2027, 3, 21), null, null, "Y", null));
        assertThat(updated.schdlNm()).isEqualTo("전사 교육(변경)");
    }

    @Test
    void 달에_걸쳐_있는_일정도_그_달의_달력에_나온다() {
        Long userId = signup("schdl13", "홍길동").userId();
        // 2 월에 시작해 4 월에 끝난다. 3 월 달력에도 보여야 한다.
        scheduleService.insertSchedule(userId,
                personal("장기 프로젝트", LocalDate.of(2027, 2, 20), LocalDate.of(2027, 4, 10)));

        List<ScheduleResponse> month = scheduleService.selectSchedules(userId, MONTH_FROM, MONTH_TO);

        assertThat(month).extracting(ScheduleResponse::schdlNm).contains("장기 프로젝트");
    }

    @Test
    void 종료일자가_시작일자보다_빠르면_거부한다() {
        Long userId = signup("schdl14", "홍길동").userId();

        assertThatThrownBy(() -> scheduleService.insertSchedule(userId,
                personal("거꾸로", LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 9))))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("종료일자");
    }

    @Test
    void 종일이_아니면_시각을_입력해야_한다() {
        Long userId = signup("schdl15", "홍길동").userId();

        assertThatThrownBy(() -> scheduleService.insertSchedule(userId,
                new ScheduleRequest(ScheduleCode.SE_PERSONAL, "시각 없음", null, null,
                        LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 10), null, null, "N", null)))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("시각");
    }

    @Test
    void 하루짜리_일정은_종료시각이_시작시각보다_빠를_수_없다() {
        Long userId = signup("schdl16", "홍길동").userId();

        assertThatThrownBy(() -> scheduleService.insertSchedule(userId,
                new ScheduleRequest(ScheduleCode.SE_PERSONAL, "거꾸로", null, null,
                        LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 10), "15:00", "14:00", "N", null)))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("종료시각");
    }

    @Test
    void 종일일정에는_시각을_남기지_않는다() {
        Long userId = signup("schdl17", "홍길동").userId();

        ScheduleResponse created = scheduleService.insertSchedule(userId,
                new ScheduleRequest(ScheduleCode.SE_PERSONAL, "연차", null, null,
                        LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 10), "10:00", "11:00", "Y", null));

        assertThat(created.aldayYn()).isEqualTo("Y");
        assertThat(created.bgnTm()).isNull();
        assertThat(created.endTm()).isNull();
    }

    @Test
    void 일정을_지우면_달력에서_사라진다() {
        Long userId = signup("schdl18", "홍길동").userId();
        Long schdlId = scheduleService.insertSchedule(userId,
                personal("지울 일정", LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 10))).schdlId();

        scheduleService.deleteSchedule(userId, schdlId);

        assertThat(scheduleService.selectSchedules(userId, MONTH_FROM, MONTH_TO))
                .extracting(ScheduleResponse::schdlNm).doesNotContain("지울 일정");
    }

    @Test
    void 한_번에_조회할_수_있는_기간을_넘기면_거부한다() {
        Long userId = signup("schdl19", "홍길동").userId();

        assertThatThrownBy(() -> scheduleService.selectSchedules(userId,
                LocalDate.of(2020, 1, 1), LocalDate.of(2030, 1, 1)))
                .isInstanceOf(BadRequestException.class);
    }
}
