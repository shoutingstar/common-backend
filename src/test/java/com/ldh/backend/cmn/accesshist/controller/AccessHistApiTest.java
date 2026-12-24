package com.ldh.backend.cmn.accesshist.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.util.List;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;
import com.ldh.backend.cmn.accesshist.dto.PageAccessHistResponse;
import com.ldh.backend.cmn.accesshist.dto.PrvcAccessHistResponse;
import com.ldh.backend.cmn.accesshist.service.EgovPageAccessHistService;
import com.ldh.backend.cmn.accesshist.service.EgovPrvcAccessHistService;
import com.ldh.backend.cmn.accesshist.util.PrvcSubject;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.vo.UserVO;
import com.ldh.backend.cmn.util.CookieUtil;
import com.ldh.backend.cmn.util.JwtProvider;

import jakarta.servlet.http.Cookie;

/**
 * 페이지·개인정보 접속이력이 실제 요청에 맞춰 쌓이는지 본다.
 * 인터셉터 차례와 예외 처리까지 맞물려야 하므로 서비스가 아니라 요청을 보내 확인한다.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
@Transactional
class AccessHistApiTest {

    private static final String IP = "192.168.0.77";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserDAO userDAO;
    @Autowired
    private JwtProvider jwtProvider;
    @Autowired
    private EgovPageAccessHistService pageAccessHistService;
    @Autowired
    private EgovPrvcAccessHistService prvcAccessHistService;

    private UserVO admin;
    private UserVO user;

    @BeforeEach
    void setUp() {
        admin = insertUser("apiadmin", "ADMIN");
        user = insertUser("apiuser", "USER");
    }

    private UserVO insertUser(String loginId, String authCd) {
        UserVO vo = new UserVO();
        vo.setLoginId(loginId);
        vo.setUserNm("이름-" + loginId);
        vo.setPassword("not-used");
        vo.setEmail(loginId + "@example.com");
        vo.setMobileNo("010-0000-0000");
        vo.setEmailVrfcYn("Y");
        vo.setAuthCd(authCd);
        userDAO.insert(vo);
        return vo;
    }

    private Cookie login(UserVO who) {
        return new Cookie(CookieUtil.ACCESS_TOKEN_COOKIE,
                jwtProvider.createAccessToken(who.getUserId(), who.getLoginId()));
    }

    private static AccessHistSearchRequest today(String authCd, String rslt) {
        LocalDate today = LocalDate.now();
        return new AccessHistSearchRequest(today, today, authCd, rslt, 1, AccessHistSearchRequest.MAX_SIZE);
    }

    private List<PageAccessHistResponse> pageRows(UserVO who) {
        return pageAccessHistService.selectPageAccessHistList(today(null, null)).content().stream()
                .filter(h -> who.getLoginId().equals(h.loginId())).toList();
    }

    private List<PrvcAccessHistResponse> prvcRows(UserVO who) {
        return prvcAccessHistService.selectPrvcAccessHistList(today(null, null)).content().stream()
                .filter(h -> who.getLoginId().equals(h.loginId())).toList();
    }

    private void openPage(UserVO who, String pageUrl) throws Exception {
        mockMvc.perform(post("/api/page-access").cookie(login(who)).header("X-Real-IP", IP)
                .contentType(MediaType.APPLICATION_JSON).content("{\"pageUrl\":\"" + pageUrl + "\"}"))
                .andExpect(status().isNoContent());
    }

    // --- 페이지 접속이력 ---------------------------------------------------

    @Test
    void recordsPageWithRegisteredMenuAndProgramName() throws Exception {
        openPage(admin, "/system/dept");

        PageAccessHistResponse row = pageRows(admin).get(0);
        assertThat(row.menuNm()).isEqualTo("시스템관리 > 부서관리");
        assertThat(row.pageNm()).isEqualTo("부서관리");
        assertThat(row.accessRsltNm()).isEqualTo("성공");
        assertThat(row.failRsn()).isNull();
        assertThat(row.authNm()).isEqualTo("관리자");
        assertThat(row.userNm()).isEqualTo("이름-apiadmin");
        assertThat(row.accessIp()).isEqualTo(IP);
        assertThat(row.accessDt()).isNotNull();
    }

    /** 화면이 뭐라고 하든 권한은 서버가 판정한다. 대소문자나 끝의 / 로 빠져나가지 못한다. */
    @Test
    void recordsFailureWhenUserOpensAdminPage() throws Exception {
        openPage(user, "/system/dept");
        openPage(user, "/SYSTEM/dept/");

        assertThat(pageRows(user)).hasSize(2).allSatisfy(row -> {
            assertThat(row.pageNm()).isEqualTo("부서관리");
            assertThat(row.accessRsltNm()).isEqualTo("실패");
            assertThat(row.failRsn()).isEqualTo("접근 권한 없음");
        });
    }

    @Test
    void recordsPagesThatAreNotInTheMenu() throws Exception {
        openPage(user, "/");
        openPage(user, "/mypage");
        openPage(user, "/not-registered");

        assertThat(pageRows(user)).extracting(PageAccessHistResponse::pageNm)
                .containsExactlyInAnyOrder("홈", "마이페이지", "/not-registered");
        assertThat(pageRows(user)).allSatisfy(row -> {
            assertThat(row.menuNm()).isNull();
            assertThat(row.accessRsltNm()).isEqualTo("성공");
        });
    }

    @Test
    void rejectsBadPageUrlAndAnonymous() throws Exception {
        for (String bad : List.of("", "http://evil.example", "/a b", "/a?token=1", "/" + "x".repeat(200))) {
            mockMvc.perform(post("/api/page-access").cookie(login(user))
                    .contentType(MediaType.APPLICATION_JSON).content("{\"pageUrl\":\"" + bad + "\"}"))
                    .andExpect(status().isBadRequest());
        }
        mockMvc.perform(post("/api/page-access")
                .contentType(MediaType.APPLICATION_JSON).content("{\"pageUrl\":\"/\"}"))
                .andExpect(status().isUnauthorized());
        assertThat(pageRows(user)).isEmpty();
    }

    @Test
    void filtersPageHistoryByAuthorityAndResult() throws Exception {
        openPage(admin, "/schedule");
        openPage(user, "/schedule");
        openPage(user, "/system/user");

        assertThat(pageAccessHistService.selectPageAccessHistList(today("ADMIN", null)).content())
                .allSatisfy(row -> assertThat(row.authCd()).isEqualTo("ADMIN"));
        assertThat(pageAccessHistService.selectPageAccessHistList(today("USER", "F")).content())
                .extracting(PageAccessHistResponse::pageNm).containsExactly("사용자계정관리");
    }

    // --- 개인정보 접속이력 -------------------------------------------------

    @Test
    void recordsAccountListWithShownRowCount() throws Exception {
        mockMvc.perform(get("/api/users/accounts").param("loginId", "apiu").cookie(login(admin))
                .header("X-Real-IP", IP)).andExpect(status().isOk());

        assertThat(prvcRows(admin)).hasSize(1);
        PrvcAccessHistResponse row = prvcRows(admin).get(0);
        assertThat(row.menuNm()).isEqualTo("시스템관리 > 사용자계정관리");
        assertThat(row.pageNm()).isEqualTo("사용자계정관리");
        assertThat(row.accessRsltNm()).isEqualTo("성공");
        assertThat(row.prcsTypeNm()).isEqualTo("조회");
        assertThat(row.prcsCnt()).isEqualTo(1);
        assertThat(row.trgtList()).containsExactly("이름-apiuser(apiuser)");
        assertThat(row.prcsRsltNm()).isEqualTo("성공");
        assertThat(row.failRsn()).isNull();
        assertThat(row.accessIp()).isEqualTo(IP);
    }

    @Test
    void recordsUpdateAndItsFailureReason() throws Exception {
        mockMvc.perform(put("/api/users/{id}/authority", user.getUserId()).cookie(login(admin))
                .contentType(MediaType.APPLICATION_JSON).content("{\"authCd\":\"USER\"}"))
                .andExpect(status().isOk());
        assertThat(prvcRows(admin).get(0)).satisfies(row -> {
            assertThat(row.pageNm()).isEqualTo("메뉴관리");
            assertThat(row.prcsTypeNm()).isEqualTo("수정");
            assertThat(row.trgtList()).containsExactly("이름-apiuser(apiuser)");
            assertThat(row.prcsCnt()).isEqualTo(1);
            assertThat(row.prcsRsltNm()).isEqualTo("성공");
        });

        // 권한은 있지만 처리하다 거절된 경우: 접속은 성공, 처리는 실패다
        mockMvc.perform(put("/api/users/{id}/account", admin.getUserId()).cookie(login(admin))
                .contentType(MediaType.APPLICATION_JSON).content("{\"authCd\":\"USER\",\"acntSttsCd\":\"01\"}"))
                .andExpect(status().isBadRequest());
        assertThat(prvcRows(admin).get(0)).satisfies(row -> {
            assertThat(row.accessRsltNm()).isEqualTo("성공");
            assertThat(row.prcsRsltNm()).isEqualTo("실패");
            assertThat(row.prcsCnt()).isZero();
            assertThat(row.trgtList()).containsExactly("이름-apiadmin(apiadmin)");
            assertThat(row.failRsn()).isEqualTo("본인의 계정권한과 계정상태는 바꿀 수 없습니다.");
        });

        // 우리 예외가 아닌 것은 문구를 옮기지 않는다
        mockMvc.perform(put("/api/users/{id}/account", "abc").cookie(login(admin))
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        assertThat(prvcRows(admin).get(0).failRsn()).isEqualTo("잘못된 요청");
        assertThat(prvcRows(admin).get(0).trgtList()).isEmpty();
    }

    /** 막힌 시도라도 누구를 고치려 했는지는 남는다. */
    @Test
    void recordsWhomABlockedUpdateAimedAt() throws Exception {
        mockMvc.perform(put("/api/users/{id}/authority", admin.getUserId()).cookie(login(user))
                .contentType(MediaType.APPLICATION_JSON).content("{\"authCd\":\"USER\"}"))
                .andExpect(status().isForbidden());

        assertThat(prvcRows(user).get(0)).satisfies(row -> {
            assertThat(row.failRsn()).isEqualTo("접근 권한 없음");
            assertThat(row.trgtList()).containsExactly("이름-apiadmin(apiadmin)");
        });
    }

    /** 이력에 적힌 대상자를 본 것도 그 사람의 정보를 본 것이다. */
    @Test
    void recordsSubjectsShownInsidePrivacyHistory() throws Exception {
        mockMvc.perform(get("/api/users/accounts").param("loginId", "apiu").cookie(login(admin)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/access-hist/prvc").cookie(login(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].trgtList[0]").value("이름-apiuser(apiuser)"))
                .andExpect(jsonPath("$.content[0].prvcSubjects").doesNotExist());

        assertThat(prvcRows(admin).get(0).trgtList())
                .contains("이름-apiadmin(apiadmin)", "이름-apiuser(apiuser)").doesNotHaveDuplicates();
    }

    /** 이름에 줄바꿈을 넣어 다른 사람을 대상자로 꾸미지 못한다. */
    @Test
    void subjectLabelCannotForgeAnotherPerson() {
        String label = PrvcSubject.label("홍\n관리자(admin)", "hong");
        assertThat(PrvcSubject.split(PrvcSubject.join(List.of(label, label)))).containsExactly("홍 관리자(admin)(hong)");
        assertThat(PrvcSubject.label(null, "ghost")).isNull();
        assertThat(PrvcSubject.summary(List.of("가(a)", "나(b)", "다(c)"), 10)).isEqualTo("가(a), 나(b) 외 1명");
    }

    /** 권한이 없어 막힌 시도도 남아야 한다. 인터셉터 차례가 바뀌면 이 테스트가 깨진다. */
    @Test
    void recordsBlockedAttemptByOrdinaryUser() throws Exception {
        mockMvc.perform(get("/api/users").cookie(login(user))).andExpect(status().isForbidden());

        assertThat(prvcRows(user)).hasSize(1);
        assertThat(prvcRows(user).get(0)).satisfies(row -> {
            assertThat(row.accessRsltNm()).isEqualTo("실패");
            assertThat(row.prcsRsltNm()).isEqualTo("실패");
            assertThat(row.prcsCnt()).isZero();
            assertThat(row.failRsn()).isEqualTo("접근 권한 없음");
        });
    }

    /** 본인 정보와 개인정보가 아닌 API 는 남기지 않는다. */
    @Test
    void doesNotRecordOwnProfileOrOtherApis() throws Exception {
        mockMvc.perform(get("/api/users/me").cookie(login(admin))).andExpect(status().isOk());
        mockMvc.perform(get("/api/users/accounts/status-codes").cookie(login(admin))).andExpect(status().isOk());
        mockMvc.perform(get("/api/depts").cookie(login(admin))).andExpect(status().isOk());

        assertThat(prvcRows(admin)).isEmpty();
    }

    @Test
    void recordsHistoryViewsAndDownloads() throws Exception {
        openPage(user, "/system/dept");
        LocalDate today = LocalDate.now();

        mockMvc.perform(get("/api/access-hist/page").param("authCd", "USER").param("rslt", "F")
                .cookie(login(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCount").value(1))
                .andExpect(jsonPath("$.content[0].pageNm").value("부서관리"));
        assertThat(prvcRows(admin).get(0)).satisfies(row -> {
            assertThat(row.pageNm()).isEqualTo("접속이력조회");
            assertThat(row.prcsTypeNm()).isEqualTo("조회");
            assertThat(row.prcsCnt()).isEqualTo(1);
        });

        byte[] excel = mockMvc.perform(get("/api/access-hist/prvc/excel")
                .param("fromDe", today.toString()).param("toDe", today.toString()).cookie(login(admin)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray();

        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(excel))) {
            Sheet sheet = workbook.getSheetAt(0);
            assertThat(sheet.getRow(0).getCell(0).getStringCellValue()).isEqualTo("순번");
            assertThat(sheet.getRow(0).getCell(1).getStringCellValue()).isEqualTo("접속 메뉴 정보");
            assertThat(sheet.getRow(0).getCell(5).getStringCellValue()).isEqualTo("접속자 정보");
            assertThat(sheet.getRow(0).getCell(10).getStringCellValue()).isEqualTo("개인정보 처리 정보");
            assertThat(sheet.getRow(1)).extracting(cell -> cell.getStringCellValue()).containsExactly(
                    "", "접속 일시", "접속 메뉴", "페이지명", "접속 결과",
                    "계정권한", "아이디", "이름", "부서명", "접속지 IP",
                    "처리 유형", "처리건수", "처리 대상자", "처리 결과", "실패 사유");
            assertThat(sheet.getMergedRegions()).extracting(region -> region.formatAsString())
                    .containsExactlyInAnyOrder("A1:A2", "B1:E1", "F1:J1", "K1:O1");
            assertThat(sheet.getRow(2).getCell(0).getNumericCellValue()).isEqualTo(1);

            // 내려받은 줄 수가 그대로 처리건수로 남는다
            assertThat(prvcRows(admin).get(0)).satisfies(row -> {
                assertThat(row.prcsTypeNm()).isEqualTo("다운로드");
                assertThat(row.prcsCnt()).isEqualTo(sheet.getLastRowNum() - 1);
                assertThat(row.trgtList()).contains("이름-apiadmin(apiadmin)");
            });
        }
    }

    @Test
    void historyApisAreAdminOnly() throws Exception {
        for (String path : List.of("", "/excel", "/page", "/page/excel", "/prvc", "/prvc/excel")) {
            mockMvc.perform(get("/api/access-hist" + path).cookie(login(user))).andExpect(status().isForbidden());
            mockMvc.perform(get("/api/access-hist" + path)).andExpect(status().isUnauthorized());
        }
    }
}
