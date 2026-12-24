package com.ldh.backend.cmn.authhist.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;
import com.ldh.backend.cmn.dept.dto.DeptRequest;
import com.ldh.backend.cmn.dept.service.EgovDeptService;
import com.ldh.backend.cmn.login.dao.EmailAuthDAO;
import com.ldh.backend.cmn.login.util.EmailAuthPurpose;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.vo.UserVO;
import com.ldh.backend.cmn.util.CookieUtil;
import com.ldh.backend.cmn.util.JwtProvider;
import com.ldh.backend.cmn.workauth.dto.WorkAuthRequest;
import com.ldh.backend.cmn.workauth.service.EgovWorkAuthService;

import jakarta.servlet.http.Cookie;

/** 이용 신청부터 승인·반려, 권한 변경 기록까지 실제 요청을 보내 확인한다. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
@Transactional
class AuthHistApiTest {

    private static final String PASSWORD = "Before!2026";
    private static final String APLY_IP = "10.0.0.7";
    private static final String ADMIN_IP = "10.0.0.1";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserDAO userDAO;
    @Autowired
    private EmailAuthDAO emailAuthDAO;
    @Autowired
    private JwtProvider jwtProvider;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private EgovDeptService deptService;
    @Autowired
    private EgovWorkAuthService workAuthService;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private UserVO admin;
    private Long deptId;
    private Long workAuthId;

    @BeforeEach
    void setUp() {
        admin = insertUser("authadmin", "ADMIN");
        deptId = deptService.insertDept(new DeptRequest("AH_HR", "인사팀", null, 1, "Y")).deptId();
        workAuthId = workAuthService.insertWorkAuth(new WorkAuthRequest("AH_PAY", "급여담당", null, 1, "Y"))
                .workAuthId();
    }

    private UserVO insertUser(String loginId, String authCd) {
        UserVO vo = new UserVO();
        vo.setLoginId(loginId);
        vo.setUserNm("이름-" + loginId);
        vo.setPassword(passwordEncoder.encode(PASSWORD));
        vo.setEmail(loginId + "@example.com");
        vo.setEmailVrfcYn("Y");
        vo.setAuthCd(authCd);
        userDAO.insert(vo);
        return vo;
    }

    private byte[] perform(UserVO who, MockHttpServletRequestBuilder request, String json, String ip, int expected)
            throws Exception {
        if (who != null) {
            request.cookie(new Cookie(CookieUtil.ACCESS_TOKEN_COOKIE,
                    jwtProvider.createAccessToken(who.getUserId(), who.getLoginId())));
        }
        if (json != null) {
            request.contentType(MediaType.APPLICATION_JSON).content(json);
        }
        return mockMvc.perform(request.header("X-Real-IP", ip)).andExpect(status().is(expected)).andReturn()
                .getResponse().getContentAsByteArray();
    }

    private String asAdmin(MockHttpServletRequestBuilder request, String json, int expected) throws Exception {
        return new String(perform(admin, request, json, ADMIN_IP, expected), StandardCharsets.UTF_8);
    }

    private String open(MockHttpServletRequestBuilder request, String json, int expected) throws Exception {
        return new String(perform(null, request, json, APLY_IP, expected), StandardCharsets.UTF_8);
    }

    private void verifyEmail(String email) throws Exception {
        open(post("/api/auth/email/send"), "{\"email\":\"%s\",\"purpose\":\"SIGNUP\"}".formatted(email), 204);
        String code = emailAuthDAO.selectLatestByEmail(email, EmailAuthPurpose.SIGNUP).orElseThrow().getVrfcCd();
        open(post("/api/auth/email/verify"),
                "{\"email\":\"%s\",\"code\":\"%s\",\"purpose\":\"SIGNUP\"}".formatted(email, code), 204);
    }

    private String signupJson(String loginId, String email, String authCd, Long dept, Long workAuth) {
        return """
                {"loginId":"%s","userNm":"신청자","password":"%s","passwordConfirm":"%s","email":"%s",
                 "mobileNo":"010-1234-5678","telNo":"","zipCd":"06236","addr":"서울","addrDetail":"101호",
                 "agreedStplatIds":[1],"deptId":%s,"chrgWork":"급여 정산","aplyAuthCd":"%s","aplyWorkAuthId":%s}
                """.formatted(loginId, PASSWORD, PASSWORD, email, dept, authCd, workAuth);
    }

    private void apply(String loginId, String authCd) throws Exception {
        String email = loginId + "@example.com";
        verifyEmail(email);
        open(post("/api/auth/signup"), signupJson(loginId, email, authCd, deptId, workAuthId), 201);
    }

    private String login(String loginId, int expected) throws Exception {
        return open(post("/api/auth/login"),
                "{\"loginId\":\"%s\",\"password\":\"%s\"}".formatted(loginId, PASSWORD), expected);
    }

    private Map<String, Object> latestApply(String loginId) throws Exception {
        List<Map<String, Object>> rows = JsonPath.read(asAdmin(get("/api/auth-hist/use-aply"), null, 200),
                "$.content[?(@.loginId == '" + loginId + "')]");
        return rows.get(0);
    }

    private String process(String loginId, String rslt, String rsn, int expected) throws Exception {
        return asAdmin(put("/api/auth-hist/use-aply/{id}", latestApply(loginId).get("useAplyHistId")),
                "{\"aprvRsltCd\":\"%s\",\"prcsRsn\":\"%s\"}".formatted(rslt, rsn), expected);
    }

    private UserVO user(String loginId) {
        return userDAO.selectByLoginId(loginId).orElseThrow();
    }

    /** 관리자 권한을 신청했다고 해서 승인 전에 관리자가 되면 안 된다. */
    @Test
    void waitsForApprovalThenGrantsWhatWasApplied() throws Exception {
        apply("aplyone", "ADMIN");

        assertThat(login("aplyone", 401)).contains("승인을 기다리는");
        assertThat(asAdmin(get("/api/ntcns"), null, 200)).contains("승인을 기다리는 이용 신청이 있습니다.");
        assertThat(user("aplyone").getAuthCd()).isEqualTo("USER");
        assertThat(user("aplyone").isActive()).isFalse();
        // 토큰을 손에 넣었다 해도 승인 전에는 관리 API 를 쓸 수 없다
        perform(user("aplyone"), get("/api/users"), null, APLY_IP, 403);
        assertThat(latestApply("aplyone"))
                .containsEntry("aprvRsltNm", "승인대기").containsEntry("aplyIp", APLY_IP)
                .containsEntry("userNm", "신청자").containsEntry("deptNm", "인사팀")
                .containsEntry("chrgWork", "급여 정산").containsEntry("aplyAuthCd", "ADMIN")
                .containsEntry("aplyWorkAuthNm", "급여담당").containsEntry("aprvDt", null);

        process("aplyone", "A", "", 200);

        login("aplyone", 200);
        assertThat(user("aplyone").getAuthCd()).isEqualTo("ADMIN");
        assertThat(user("aplyone").getWorkAuthNm()).isEqualTo("급여담당");
        assertThat(latestApply("aplyone"))
                .containsEntry("aprvRsltNm", "승인").containsEntry("mngrLoginId", "authadmin")
                .containsEntry("mngrNm", "이름-authadmin").containsEntry("prcsIp", ADMIN_IP);
        assertThat(latestApply("aplyone").get("aprvDt")).isNotNull();
        // 이미 처리한 신청은 다시 처리하지 못한다
        process("aplyone", "R", "번복", 409);
        assertThat(user("aplyone").isActive()).isTrue();
    }

    @Test
    void rejectionNeedsReasonAndAllowsReapplying() throws Exception {
        apply("aplytwo", "USER");
        assertThat(process("aplytwo", "R", " ", 400)).contains("처리 사유");
        assertThat(latestApply("aplytwo")).containsEntry("aprvRsltCd", "W");

        process("aplytwo", "R", "소속 확인 불가", 200);
        assertThat(login("aplytwo", 401)).contains("반려");
        Long userId = user("aplytwo").getUserId();

        // 반려된 아이디를 다른 이메일로는 가져갈 수 없다
        verifyEmail("someone@example.com");
        open(post("/api/auth/signup"), signupJson("aplytwo", "someone@example.com", "USER", null, null), 409);

        // 같은 이메일이면 아이디를 바꿔서도 다시 신청할 수 있고, 계정은 하나로 이어진다
        verifyEmail("aplytwo@example.com");
        open(post("/api/auth/signup"), signupJson("aplynew", "aplytwo@example.com", "USER", null, null), 201);
        assertThat(user("aplynew").getUserId()).isEqualTo(userId);
        assertThat(latestApply("aplytwo")).containsEntry("aprvRsltNm", "반려").containsEntry("prcsRsn", "소속 확인 불가");
        process("aplynew", "A", "", 200);
        login("aplynew", 200);
    }

    @Test
    void refusesOptionsThatCannotBeChosen() throws Exception {
        Long closed = deptService.insertDept(new DeptRequest("AH_OLD", "없어진팀", null, 2, "N")).deptId();
        String options = open(get("/api/auth/signup-options"), null, 200);
        assertThat(options).contains("인사팀", "급여담당", "USER").doesNotContain("없어진팀");

        verifyEmail("aplybad@example.com");
        open(post("/api/auth/signup"), signupJson("aplybad", "aplybad@example.com", "NOPE", null, null), 400);
        open(post("/api/auth/signup"), signupJson("aplybad", "aplybad@example.com", "USER", closed, null), 400);
        open(post("/api/auth/signup"), signupJson("aplybad", "aplybad@example.com", "USER", null, -1L), 400);
        assertThat(userDAO.selectByLoginId("aplybad")).isEmpty();
    }

    /** 승인 전 계정을 계정 관리 화면에서 정상으로 돌리면 승인 기록 없이 들어오게 된다. */
    @Test
    void unapprovedAccountCannotBeChangedElsewhere() throws Exception {
        apply("aplythree", "USER");
        Long userId = user("aplythree").getUserId();

        asAdmin(put("/api/users/{id}/account", userId), account("USER", null, "01", "우회"), 400);
        asAdmin(put("/api/users/{id}/authority", userId), "{\"authCd\":\"ADMIN\",\"prcsRsn\":\"우회\"}", 400);
        asAdmin(put("/api/users/{id}/dept", userId), "{\"deptId\":null}", 400);
        assertThat(asAdmin(get("/api/users"), null, 200)).doesNotContain("aplythree");

        // 관리자가 정상 계정을 승인대기로 돌릴 수도 없다
        asAdmin(put("/api/users/{id}/account", insertUser("aplynormal", "USER").getUserId()),
                account("USER", null, "04", null), 400);
    }

    private static String account(String authCd, Long workAuthId, String sttsCd, String rsn) {
        return "{\"authCd\":\"%s\",\"workAuthId\":%s,\"acntSttsCd\":\"%s\",\"chrgWork\":\"채용\",\"prcsRsn\":%s}"
                .formatted(authCd, workAuthId, sttsCd, rsn == null ? "null" : "\"" + rsn + "\"");
    }

    private List<Map<String, Object>> changes(String loginId, String query) throws Exception {
        return JsonPath.read(asAdmin(get("/api/auth-hist/auth-chg" + query), null, 200),
                "$.content[?(@.loginId == '" + loginId + "')]");
    }

    @Test
    void recordsOnlyRealAuthorityChanges() throws Exception {
        Long userId = insertUser("chgone", "USER").getUserId();

        // 권한이 그대로면 사유 없이 저장되고 이력도 남지 않는다
        asAdmin(put("/api/users/{id}/account", userId), account("USER", null, "01", null), 200);
        assertThat(changes("chgone", "")).isEmpty();
        // 권한이 바뀌는데 사유가 없으면 아무것도 바뀌지 않는다
        assertThat(asAdmin(put("/api/users/{id}/account", userId), account("USER", workAuthId, "01", " "), 400))
                .contains("처리 사유");
        asAdmin(put("/api/users/{id}/authority", userId), "{\"authCd\":\"ADMIN\"}", 400);
        assertThat(user("chgone").getWorkAuthId()).isNull();

        asAdmin(put("/api/users/{id}/account", userId), account("USER", workAuthId, "01", "급여 업무 배정"), 200);
        asAdmin(put("/api/users/{id}/authority", userId), "{\"authCd\":\"ADMIN\",\"prcsRsn\":\"운영 담당\"}", 200);

        List<Map<String, Object>> rows = changes("chgone", "");
        assertThat(rows).hasSize(2);
        assertThat(rows.get(1)).containsEntry("bfrAuth", "일반사용자 / -")
                .containsEntry("aftAuth", "일반사용자 / 급여담당").containsEntry("chrgWork", "채용")
                .containsEntry("prcsRsn", "급여 업무 배정").containsEntry("mngrLoginId", "authadmin")
                .containsEntry("mngrNm", "이름-authadmin").containsEntry("prcsIp", ADMIN_IP);
        assertThat(rows.get(0)).containsEntry("aftAuth", "관리자 / 급여담당").containsEntry("prcsRsn", "운영 담당");
        // 계정권한 조건은 바뀌기 전과 후를 모두 본다
        assertThat(changes("chgone", "?authCd=ADMIN")).hasSize(1);
        assertThat(changes("chgone", "?authCd=USER")).hasSize(2);
    }

    @Test
    void adminCannotChangeOwnAuthority() throws Exception {
        asAdmin(put("/api/users/{id}/account", admin.getUserId()), account("ADMIN", workAuthId, "01", "본인"), 400);
        asAdmin(put("/api/users/{id}/authority", admin.getUserId()),
                "{\"authCd\":\"USER\",\"prcsRsn\":\"본인\"}", 400);
        assertThat(user("authadmin").getAuthCd()).isEqualTo("ADMIN");
    }

    @Test
    void filtersByApprovalResult() throws Exception {
        apply("aplyfour", "USER");
        String waiting = asAdmin(get("/api/auth-hist/use-aply").param("rslt", "W"), null, 200);
        String approved = asAdmin(get("/api/auth-hist/use-aply").param("rslt", "A"), null, 200);
        assertThat(waiting).contains("aplyfour");
        assertThat(approved).doesNotContain("aplyfour");
    }

    @Test
    void onlyAdminCanSeeAndProcess() throws Exception {
        apply("aplyfive", "USER");
        UserVO plain = insertUser("plainuser", "USER");
        Object id = latestApply("aplyfive").get("useAplyHistId");
        for (String path : List.of("/use-aply", "/use-aply/excel", "/auth-chg", "/auth-chg/excel")) {
            perform(plain, get("/api/auth-hist" + path), null, APLY_IP, 403);
            perform(null, get("/api/auth-hist" + path), null, APLY_IP, 401);
        }
        perform(plain, put("/api/auth-hist/use-aply/{id}", id), "{\"aprvRsltCd\":\"A\"}", APLY_IP, 403);
        perform(plain, get("/api/work-auths"), null, APLY_IP, 403);
        assertThat(latestApply("aplyfive")).containsEntry("aprvRsltCd", "W");
        asAdmin(put("/api/auth-hist/use-aply/{id}", -1), "{\"aprvRsltCd\":\"A\"}", 404);
        asAdmin(put("/api/auth-hist/use-aply/{id}", id), "{\"aprvRsltCd\":\"W\"}", 400);
    }

    /** 신청자의 개인정보를 다루고 권한을 준 일이므로 개인정보 이력과 관리자 업무이력에 모두 남아야 한다. */
    @Test
    void processingIsRecordedInOtherHistories() throws Exception {
        apply("aplysix", "USER");
        process("aplysix", "A", "확인", 200);

        assertThat(jdbcTemplate.queryForObject("SELECT work_cn FROM cmn_admin_work_hist"
                + " WHERE info_se_cd = '12' AND login_id = 'authadmin'", String.class))
                .contains("신청자(aplysix) - 승인", "일반사용자 / 급여담당");
        assertThat(jdbcTemplate.queryForObject("SELECT trgt_info FROM cmn_prvc_access_hist"
                + " WHERE page_nm = '접근권한이력조회' AND prcs_type_cd = 'U'", String.class))
                .isEqualTo("신청자(aplysix)");
    }

    private Sheet sheet(String path) throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook(
                new ByteArrayInputStream(perform(admin, get(path), null, ADMIN_IP, 200)))) {
            return workbook.getSheetAt(0);
        }
    }

    private static List<String> texts(Row row) {
        java.util.ArrayList<String> texts = new java.util.ArrayList<>();
        row.forEach(cell -> texts.add(cell.getStringCellValue()));
        return texts;
    }

    @Test
    void excelHasTheRequestedColumns() throws Exception {
        apply("aplyxls", "USER");
        Sheet aply = sheet("/api/auth-hist/use-aply/excel");
        assertThat(texts(aply.getRow(0))).contains("순번", "이용 신청 정보", "권한 승인 정보");
        assertThat(texts(aply.getRow(1))).containsExactly("", "신청 일시", "아이디", "이름", "부서명", "담당 업무",
                "접속지 IP", "승인 일시", "승인 결과", "신청 계정권한", "신청 업무권한", "관리자 아이디", "관리자 이름",
                "처리 사유", "접속지 IP");
        assertThat(aply.getRow(2).getCell(2).getStringCellValue()).isEqualTo("aplyxls");

        Sheet chg = sheet("/api/auth-hist/auth-chg/excel");
        assertThat(texts(chg.getRow(0))).contains("순번", "권한 변경 대상 정보", "권한 변경 관리자 정보");
        assertThat(texts(chg.getRow(1))).containsExactly("", "변경 일시", "변경 전 계정/업무권한",
                "변경 후 계정/업무권한", "아이디", "이름", "부서명", "담당 업무", "관리자 아이디", "관리자 이름",
                "처리 사유", "접속지 IP");
    }
}
