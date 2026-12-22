package com.ldh.backend.cmn.accesshist.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.accesshist.dto.AccessHistResponse;
import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;
import com.ldh.backend.cmn.accesshist.util.AccessHistCode;
import com.ldh.backend.cmn.dept.dto.DeptRequest;
import com.ldh.backend.cmn.dept.dto.DeptResponse;
import com.ldh.backend.cmn.dept.service.EgovDeptService;
import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.exception.UnauthorizedException;
import com.ldh.backend.cmn.login.dao.EmailAuthDAO;
import com.ldh.backend.cmn.login.dto.LoginRequest;
import com.ldh.backend.cmn.login.dto.LoginResult;
import com.ldh.backend.cmn.login.dto.SignupRequest;
import com.ldh.backend.cmn.login.service.EgovLoginService;
import com.ldh.backend.cmn.login.util.EmailAuthPurpose;
import com.ldh.backend.cmn.user.dto.UserResponse;
import com.ldh.backend.cmn.user.service.EgovUserService;

/**
 * 접속 이력이 로그인·로그아웃에 맞춰 쌓이는지, 조회 조건이 듣는지 확인한다.
 *
 * 실패 이력은 일부러 따로 떼어 낸 트랜잭션에 적히므로 이 테스트가 끝나도 되돌아가지 않는다.
 * 그래서 전체 건수로 단정하지 않고 아이디로 걸러서 확인한다.
 */
@SpringBootTest
@ActiveProfiles("h2")
@Transactional
class EgovAccessHistServiceTest {

    private static final String PASSWORD = "password1234";
    private static final String IP = "192.168.0.50";

    @Autowired
    private EgovAccessHistService accessHistService;

    @Autowired
    private EgovLoginService loginService;

    @Autowired
    private EgovUserService userService;

    @Autowired
    private EgovDeptService deptService;

    @Autowired
    private EmailAuthDAO emailAuthDAO;

    /** 이메일 인증까지 마치고 가입시킨다. 인증코드는 개발용 구현이 로그로만 내보내 DB 에서 읽는다. */
    private UserResponse signup(String loginId) {
        String email = loginId + "@example.com";
        loginService.sendEmailCode(email, EmailAuthPurpose.SIGNUP);
        String code = emailAuthDAO.selectLatestByEmail(email, EmailAuthPurpose.SIGNUP)
                .orElseThrow().getVrfcCd();
        loginService.verifyEmailCode(email, code, EmailAuthPurpose.SIGNUP);
        return loginService.insertUser(new SignupRequest(loginId, "홍길동", PASSWORD, PASSWORD, email,
                "010-1234-5678", "", "06236", "서울 강남구 테헤란로 1", "101호", true));
    }

    /** 오늘 기록을 전부 가져와 아이디로 거른다. */
    private List<AccessHistResponse> todayOf(String loginId) {
        LocalDate today = LocalDate.now();
        return accessHistService
                .selectAccessHistList(new AccessHistSearchRequest(today, today, null,
                        AccessHistCode.RSLT_ALL, 1, AccessHistSearchRequest.MAX_SIZE))
                .content().stream()
                .filter(h -> loginId.equals(h.loginId()))
                .toList();
    }

    @Test
    void recordsLoginSuccess() {
        signup("hist1");
        loginService.login(new LoginRequest("hist1", PASSWORD), IP);

        List<AccessHistResponse> rows = todayOf("hist1");
        assertThat(rows).hasSize(1);

        AccessHistResponse row = rows.get(0);
        assertThat(row.loginRsltCd()).isEqualTo(AccessHistCode.RSLT_SUCCESS);
        assertThat(row.loginRsltNm()).isEqualTo("성공");
        assertThat(row.userNm()).isEqualTo("홍길동");
        assertThat(row.authCd()).isEqualTo("USER");
        assertThat(row.accessIp()).isEqualTo(IP);
        assertThat(row.loginDt()).isNotNull();
        assertThat(row.logoutDt()).isNull();
        assertThat(row.failRsn()).isNull();
    }

    @Test
    void recordsDeptNameAtLoginTime() {
        UserResponse user = signup("hist2");
        DeptResponse dept = deptService.insertDept(new DeptRequest("HIST", "이력팀", null, 1, "Y"));
        userService.updateUserDept(user.userId(), dept.deptId());

        loginService.login(new LoginRequest("hist2", PASSWORD), IP);

        assertThat(todayOf("hist2").get(0).deptNm()).isEqualTo("이력팀");
    }

    /** 로그인이 실패하면 그 트랜잭션은 되돌아간다. 그래도 실패 이력은 남아야 한다. */
    @Test
    void recordsWrongPasswordEvenThoughLoginRolledBack() {
        signup("hist3");

        assertThatThrownBy(() -> loginService.login(new LoginRequest("hist3", "wrong-password"), IP))
                .isInstanceOf(UnauthorizedException.class);

        List<AccessHistResponse> rows = todayOf("hist3");
        assertThat(rows).isNotEmpty();
        assertThat(rows.get(0).loginRsltCd()).isEqualTo(AccessHistCode.RSLT_FAIL);
        assertThat(rows.get(0).loginRsltNm()).isEqualTo("실패");
        assertThat(rows.get(0).failRsn()).isEqualTo(AccessHistCode.FAIL_WRONG_PASSWORD);
    }

    /** 없는 아이디로 시도해도 "누가 뭘로 들어오려 했는지" 는 남아야 한다. */
    @Test
    void recordsUnknownLoginId() {
        String unknown = "nosuchuser-" + System.nanoTime();

        assertThatThrownBy(() -> loginService.login(new LoginRequest(unknown, PASSWORD), IP))
                .isInstanceOf(UnauthorizedException.class);

        List<AccessHistResponse> rows = todayOf(unknown);
        assertThat(rows).hasSize(1);
        assertThat(rows.get(0).failRsn()).isEqualTo(AccessHistCode.FAIL_NO_SUCH_ID);
        assertThat(rows.get(0).userNm()).isNull();
        assertThat(rows.get(0).accessIp()).isEqualTo(IP);
    }

    @Test
    void stampsLogoutTime() {
        signup("hist4");
        LoginResult result = loginService.login(new LoginRequest("hist4", PASSWORD), IP);

        assertThat(todayOf("hist4").get(0).logoutDt()).isNull();

        loginService.logout(result.tokens().refreshToken());

        assertThat(todayOf("hist4").get(0).logoutDt()).isNotNull();
    }

    @Test
    void filtersByLoginResult() {
        signup("hist5");
        loginService.login(new LoginRequest("hist5", PASSWORD), IP);
        assertThatThrownBy(() -> loginService.login(new LoginRequest("hist5", "wrong-password"), IP))
                .isInstanceOf(UnauthorizedException.class);

        LocalDate today = LocalDate.now();

        List<AccessHistResponse> success = accessHistService
                .selectAccessHistList(new AccessHistSearchRequest(today, today, null,
                        AccessHistCode.RSLT_SUCCESS, 1, AccessHistSearchRequest.MAX_SIZE))
                .content().stream().filter(h -> "hist5".equals(h.loginId())).toList();
        assertThat(success).hasSize(1);
        assertThat(success.get(0).loginRsltCd()).isEqualTo(AccessHistCode.RSLT_SUCCESS);

        List<AccessHistResponse> fail = accessHistService
                .selectAccessHistList(new AccessHistSearchRequest(today, today, null,
                        AccessHistCode.RSLT_FAIL, 1, AccessHistSearchRequest.MAX_SIZE))
                .content().stream().filter(h -> "hist5".equals(h.loginId())).toList();
        assertThat(fail).hasSize(1);
        assertThat(fail.get(0).loginRsltCd()).isEqualTo(AccessHistCode.RSLT_FAIL);
    }

    @Test
    void filtersByAuthority() {
        signup("hist6");
        loginService.login(new LoginRequest("hist6", PASSWORD), IP);

        LocalDate today = LocalDate.now();

        // 가입하면 USER 권한이므로 ADMIN 으로 걸러내면 빠진다
        assertThat(accessHistService
                .selectAccessHistList(new AccessHistSearchRequest(today, today, "ADMIN",
                        AccessHistCode.RSLT_ALL, 1, AccessHistSearchRequest.MAX_SIZE))
                .content().stream().filter(h -> "hist6".equals(h.loginId())).toList())
                .isEmpty();

        assertThat(accessHistService
                .selectAccessHistList(new AccessHistSearchRequest(today, today, "USER",
                        AccessHistCode.RSLT_ALL, 1, AccessHistSearchRequest.MAX_SIZE))
                .content().stream().filter(h -> "hist6".equals(h.loginId())).toList())
                .hasSize(1);
    }

    /** 어제까지로 조회하면 오늘 기록은 빠져야 한다. 종료일 경계가 제대로 걸리는지 본다. */
    @Test
    void filtersByPeriod() {
        signup("hist7");
        loginService.login(new LoginRequest("hist7", PASSWORD), IP);

        LocalDate yesterday = LocalDate.now().minusDays(1);

        assertThat(accessHistService
                .selectAccessHistList(new AccessHistSearchRequest(yesterday.minusDays(7), yesterday,
                        null, AccessHistCode.RSLT_ALL, 1, AccessHistSearchRequest.MAX_SIZE))
                .content().stream().filter(h -> "hist7".equals(h.loginId())).toList())
                .isEmpty();
    }

    /** 종료일 당일 기록이 빠지지 않아야 한다 (23:59:59 까지 넓혀서 보는지). */
    @Test
    void includesRecordsOnTheLastDay() {
        signup("hist8");
        loginService.login(new LoginRequest("hist8", PASSWORD), IP);

        LocalDate today = LocalDate.now();
        assertThat(todayOf("hist8")).hasSize(1);
        assertThat(accessHistService
                .selectAccessHistList(new AccessHistSearchRequest(today, today, null,
                        AccessHistCode.RSLT_ALL, 1, AccessHistSearchRequest.MAX_SIZE))
                .totalCount()).isPositive();
    }

    @Test
    void rejectsReversedPeriod() {
        LocalDate today = LocalDate.now();

        assertThatThrownBy(() -> accessHistService.selectAccessHistList(
                new AccessHistSearchRequest(today, today.minusDays(1), null,
                        AccessHistCode.RSLT_ALL, 1, 10)))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("시작일");
    }

    @Test
    void limitsPageSize() {
        AccessHistSearchRequest request = new AccessHistSearchRequest(null, null, null,
                AccessHistCode.RSLT_ALL, 1, 9999);

        // 달라는 대로 주지 않고 상한까지만 준다
        assertThat(request.sizeOrDefault()).isEqualTo(AccessHistSearchRequest.MAX_SIZE);
        assertThat(accessHistService.selectAccessHistList(request).size())
                .isEqualTo(AccessHistSearchRequest.MAX_SIZE);
    }

    @Test
    void firstPageWhenPageIsMissing() {
        AccessHistSearchRequest request = new AccessHistSearchRequest(null, null, null, null, null, null);

        assertThat(request.pageOrFirst()).isEqualTo(1);
        assertThat(request.sizeOrDefault()).isEqualTo(AccessHistSearchRequest.DEFAULT_SIZE);
        // 결과를 ALL 이 아닌 null 로 줘도 조건에서 빠진다
        assertThat(request.loginRsltCdOrNull()).isNull();
        assertThat(accessHistService.selectAccessHistList(request).page()).isEqualTo(1);
    }

    /** 엑셀은 화면에 보이는 쪽이 아니라 조건에 맞는 전부를 담아야 한다. */
    @Test
    void excelHasHeaderAndEveryMatchingRow() throws Exception {
        signup("hist9");
        loginService.login(new LoginRequest("hist9", PASSWORD), IP);

        LocalDate today = LocalDate.now();
        AccessHistSearchRequest request = new AccessHistSearchRequest(today, today, "USER",
                AccessHistCode.RSLT_SUCCESS, null, null);

        long totalCount = accessHistService.selectAccessHistList(request).totalCount();
        byte[] excel = accessHistService.selectAccessHistExcel(request);

        assertThat(excel).isNotEmpty();
        // .xlsx 는 zip 이라 PK 로 시작한다
        assertThat(new String(excel, 0, 2, java.nio.charset.StandardCharsets.US_ASCII)).isEqualTo("PK");

        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(excel))) {
            Sheet sheet = workbook.getSheetAt(0);
            assertThat(sheet.getSheetName()).isEqualTo("접속이력");

            Row header = sheet.getRow(0);
            assertThat(header.getCell(0).getStringCellValue()).isEqualTo("로그인 일시");
            assertThat(header.getCell(1).getStringCellValue()).isEqualTo("로그아웃 일시");
            assertThat(header.getCell(2).getStringCellValue()).isEqualTo("계정권한");
            assertThat(header.getCell(3).getStringCellValue()).isEqualTo("아이디");
            assertThat(header.getCell(4).getStringCellValue()).isEqualTo("이름");
            assertThat(header.getCell(5).getStringCellValue()).isEqualTo("부서명");
            assertThat(header.getCell(6).getStringCellValue()).isEqualTo("접속지 IP");
            assertThat(header.getCell(7).getStringCellValue()).isEqualTo("로그인 결과");
            assertThat(header.getCell(8).getStringCellValue()).isEqualTo("실패사유");

            // 머리글 한 줄을 뺀 나머지가 조회 건수와 같아야 한다
            assertThat(sheet.getLastRowNum()).isEqualTo((int) totalCount);
        }
    }

    @Test
    void excelWritesReadableAuthorityName() throws Exception {
        signup("hist10");
        loginService.login(new LoginRequest("hist10", PASSWORD), IP);

        LocalDate today = LocalDate.now();
        byte[] excel = accessHistService.selectAccessHistExcel(
                new AccessHistSearchRequest(today, today, "USER", AccessHistCode.RSLT_SUCCESS, null, null));

        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(excel))) {
            Sheet sheet = workbook.getSheetAt(0);
            // 코드(USER)가 아니라 이름(일반사용자)이 적혀야 한다
            assertThat(sheet.getRow(1).getCell(2).getStringCellValue()).isEqualTo("일반사용자");
        }
    }
}
