package com.ldh.backend.cmn.workhist.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import com.jayway.jsonpath.JsonPath;
import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;
import com.ldh.backend.cmn.accesshist.service.EgovPrvcAccessHistService;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.vo.UserVO;
import com.ldh.backend.cmn.util.CookieUtil;
import com.ldh.backend.cmn.util.JwtProvider;
import com.ldh.backend.cmn.workhist.annotation.WorkHist;
import com.ldh.backend.cmn.workhist.dto.AdminWorkHistResponse;
import com.ldh.backend.cmn.workhist.dto.UserWorkHistResponse;
import com.ldh.backend.cmn.workhist.service.EgovWorkHistService;

import jakarta.servlet.http.Cookie;

/** 업무 이력이 실제 요청에 맞춰 쌓이는지 본다. 인터셉터와 서비스가 맞물려야 하므로 요청을 보내 확인한다. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
@Transactional
class WorkHistApiTest {

    private static final String IP = "192.168.0.88";
    private static final String PASSWORD = "Before!2026";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserDAO userDAO;
    @Autowired
    private JwtProvider jwtProvider;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private EgovWorkHistService workHistService;
    @Autowired
    private EgovPrvcAccessHistService prvcAccessHistService;
    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private RequestMappingHandlerMapping handlerMapping;

    private UserVO admin;
    private UserVO user;

    @BeforeEach
    void setUp() {
        admin = insertUser("workadmin", "ADMIN");
        user = insertUser("workuser", "USER");
    }

    private UserVO insertUser(String loginId, String authCd) {
        UserVO vo = new UserVO();
        vo.setLoginId(loginId);
        vo.setUserNm("이름-" + loginId);
        vo.setPassword(passwordEncoder.encode(PASSWORD));
        vo.setEmail(loginId + "@example.com");
        vo.setMobileNo("010-1111-2222");
        vo.setEmailVrfcYn("Y");
        vo.setAuthCd(authCd);
        userDAO.insert(vo);
        return vo;
    }

    /** 보내고 응답 본문을 돌려준다. */
    private String send(UserVO who, MockHttpServletRequestBuilder request, String json, int expected)
            throws Exception {
        request.cookie(new Cookie(CookieUtil.ACCESS_TOKEN_COOKIE,
                jwtProvider.createAccessToken(who.getUserId(), who.getLoginId()))).header("X-Real-IP", IP);
        if (json != null) {
            request.contentType(MediaType.APPLICATION_JSON).content(json);
        }
        return mockMvc.perform(request).andExpect(status().is(expected)).andReturn().getResponse()
                .getContentAsString();
    }

    private static AccessHistSearchRequest today(String authCd, String rslt) {
        LocalDate today = LocalDate.now();
        return new AccessHistSearchRequest(today, today, authCd, rslt, 1, AccessHistSearchRequest.MAX_SIZE);
    }

    private List<UserWorkHistResponse> userRows(UserVO who) {
        return workHistService.selectUserWorkHistList(today(null, null)).content().stream()
                .filter(h -> who.getLoginId().equals(h.loginId())).toList();
    }

    private List<AdminWorkHistResponse> adminRows(UserVO who) {
        return workHistService.selectAdminWorkHistList(today(null, null)).content().stream()
                .filter(h -> who.getLoginId().equals(h.loginId())).toList();
    }

    private static String schedule(String seCd, String name) {
        return """
                {"schdlSeCd":"%s","schdlNm":"%s","bgnDe":"2026-12-24","endDe":"2026-12-25","aldayYn":"Y"}
                """.formatted(seCd, name);
    }

    // --- 사용자 업무 -------------------------------------------------------

    /** 개인일정의 제목은 관리자도 볼 수 없는 값이다. 이력으로도 새면 안 된다. */
    @Test
    void recordsPersonalScheduleWithoutItsTitle() throws Exception {
        String body = send(user, post("/api/schedules"), schedule("01", "병원 예약"), 201);
        int id = JsonPath.read(body, "$.schdlId");
        send(user, put("/api/schedules/{id}", id), schedule("01", "병원 재예약"), 200);
        send(user, delete("/api/schedules/{id}", id), null, 204);

        assertThat(userRows(user)).extracting(UserWorkHistResponse::workCn)
                .containsExactly("일정 삭제: 개인일정", "일정 수정: 개인일정", "일정 등록: 개인일정");
        assertThat(userRows(user)).extracting(UserWorkHistResponse::workTypeNm)
                .containsExactly("삭제", "수정", "등록");
        assertThat(userRows(user).get(0)).satisfies(row -> {
            assertThat(row.menuNm()).isEqualTo("일정관리");
            assertThat(row.pageNm()).isEqualTo("일정관리");
            assertThat(row.infoSeNm()).isEqualTo("일정");
            assertThat(row.authNm()).isEqualTo("일반사용자");
            assertThat(row.userNm()).isEqualTo("이름-workuser");
            assertThat(row.accessIp()).isEqualTo(IP);
            assertThat(row.actvDt()).isNotNull();
        });
    }

    /** 화면 기준으로 나눈다. 관리자가 해도 일정관리는 사용자 업무다. */
    @Test
    void recordsCompanyScheduleByAdminAsUserWork() throws Exception {
        send(admin, post("/api/schedules"), schedule("02", "종무식"), 201);

        assertThat(userRows(admin).get(0).workCn())
                .isEqualTo("일정 등록: 전사공용일정 - 종무식 (2026-12-24 ~ 2026-12-25)");
        assertThat(userRows(admin).get(0).authNm()).isEqualTo("관리자");
        assertThat(adminRows(admin)).isEmpty();
    }

    @Test
    void recordsProfileChangesWithoutValues() throws Exception {
        send(user, put("/api/users/me"), """
                {"userNm":"이름-workuser","mobileNo":"010-9999-8888","telNo":"","zipCd":"04524",
                 "addr":"서울 중구 세종대로 110","addrDetail":"1층"}
                """, 200);
        send(user, put("/api/users/me/password"), """
                {"currentPassword":"%s","newPassword":"After!2026x","newPasswordConfirm":"After!2026x"}
                """.formatted(PASSWORD), 204);

        assertThat(userRows(user)).extracting(UserWorkHistResponse::workCn)
                .containsExactly("비밀번호 변경", "내 정보 수정: 휴대전화번호, 주소");
        assertThat(userRows(user).get(0).pageNm()).isEqualTo("마이페이지");
        assertThat(userRows(user).get(0).menuNm()).isNull();
    }

    /** 사용자 업무에는 결과 칸이 없다. 실패까지 남기면 한 일처럼 보인다. */
    @Test
    void doesNotRecordFailedUserWork() throws Exception {
        send(user, post("/api/schedules"), schedule("02", "권한 없는 등록"), 403);
        send(user, post("/api/schedules"), schedule("01", ""), 400);
        send(user, get("/api/schedules?from=2026-12-01&to=2026-12-31"), null, 200);

        assertThat(userRows(user)).isEmpty();
        assertThat(adminRows(user)).isEmpty();
    }

    // --- 관리자 업무 -------------------------------------------------------

    @Test
    void recordsAdminWorkWithResultAndReason() throws Exception {
        String body = send(admin, post("/api/depts"), "{\"deptCd\":\"WH1\",\"deptNm\":\"이력팀\"}", 201);
        int id = JsonPath.read(body, "$.deptId");
        send(admin, post("/api/depts"), "{\"deptCd\":\"WH1\",\"deptNm\":\"겹친팀\"}", 409);
        send(admin, put("/api/depts/{id}", id), "{\"deptCd\":\"WH1\",\"deptNm\":\"기록팀\"}", 200);
        send(admin, delete("/api/depts/{id}", id), null, 204);

        assertThat(adminRows(admin)).extracting(AdminWorkHistResponse::workCn).containsExactly(
                "부서 삭제: 기록팀(WH1)", "부서 수정: 이력팀(WH1) → 기록팀(WH1)",
                "부서 등록: 겹친팀(WH1)", "부서 등록: 이력팀(WH1)");
        assertThat(adminRows(admin)).extracting(AdminWorkHistResponse::prcsRsltNm)
                .containsExactly("성공", "성공", "실패", "성공");
        assertThat(adminRows(admin)).extracting(AdminWorkHistResponse::failRsn)
                .containsExactly(null, null, "이미 쓰고 있는 부서코드입니다.", null);
        assertThat(adminRows(admin).get(0)).satisfies(row -> {
            assertThat(row.menuNm()).isEqualTo("시스템관리 > 부서관리");
            assertThat(row.pageNm()).isEqualTo("부서관리");
            assertThat(row.infoSeNm()).isEqualTo("부서");
            assertThat(row.accessIp()).isEqualTo(IP);
        });
        assertThat(userRows(admin)).isEmpty();
    }

    @Test
    void recordsWhatChangedInAnAccount() throws Exception {
        send(admin, put("/api/users/{id}/account", user.getUserId()),
                "{\"authCd\":\"ADMIN\",\"acntSttsCd\":\"02\",\"prcsRsn\":\"담당자 변경\"}", 200);
        send(admin, put("/api/users/{id}/authority", user.getUserId()), "{\"authCd\":\"ADMIN\"}", 200);
        send(admin, put("/api/users/{id}/account", admin.getUserId()),
                "{\"authCd\":\"USER\",\"acntSttsCd\":\"01\"}", 400);

        assertThat(adminRows(admin)).extracting(AdminWorkHistResponse::workCn).containsExactly(
                "사용자 계정 수정: 이름-workadmin(workadmin)",
                "사용자 권한 변경: 이름-workuser(workuser) - 바뀐 내용 없음",
                "사용자 계정 수정: 이름-workuser(workuser) - 계정권한: 일반사용자 → 관리자, 계정상태: 정상 → 잠금");
        assertThat(adminRows(admin)).extracting(AdminWorkHistResponse::trgtInfo).containsExactly(
                "이름-workadmin(workadmin)", "이름-workuser(workuser)", "이름-workuser(workuser)");
        assertThat(adminRows(admin)).extracting(AdminWorkHistResponse::pageNm)
                .containsExactly("사용자계정관리", "메뉴관리", "사용자계정관리");
    }

    @Test
    void recordsMenusAddedToAuthority() throws Exception {
        send(admin, put("/api/authorities/USER/menus"), "{\"menuIds\":[]}", 200);

        assertThat(adminRows(admin).get(0).workCn())
                .startsWith("권한별 메뉴 변경: 일반사용자(USER) - 추가: 없음 / 해제: ").contains("일정관리");
    }

    /** 권한이 없어 막힌 시도도 남아야 한다. 인터셉터 차례가 바뀌면 이 테스트가 깨진다. */
    @Test
    void recordsBlockedAdminWork() throws Exception {
        send(user, post("/api/depts"), "{\"deptCd\":\"X\",\"deptNm\":\"X\"}", 403);
        send(user, post("/api/holidays"), "{\"hldyDe\":\"2026-12-31\",\"hldyNm\":\"몰래쉬는날\"}", 403);

        assertThat(adminRows(user)).hasSize(2).allSatisfy(row -> {
            assertThat(row.prcsRsltNm()).isEqualTo("실패");
            assertThat(row.failRsn()).isEqualTo("접근 권한 없음");
        });
        assertThat(adminRows(user).get(0).workCn()).isEqualTo("공휴일 등록: 2026-12-31 몰래쉬는날");
    }

    // --- 조회·엑셀 ----------------------------------------------------------

    @Test
    void downloadsExcelAndRecordsIt() throws Exception {
        send(admin, post("/api/depts"), "{\"deptCd\":\"WH2\",\"deptNm\":\"엑셀팀\"}", 201);
        send(admin, put("/api/users/{id}/authority", user.getUserId()), "{\"authCd\":\"USER\"}", 200);
        send(user, post("/api/schedules"), schedule("01", "비밀"), 201);
        String today = LocalDate.now().toString();

        Sheet adminSheet = sheet("/api/work-hist/admin/excel", today);
        assertThat(adminSheet.getRow(0)).extracting(cell -> cell.getStringCellValue()).containsExactly(
                "순번", "활동 일시", "활동 메뉴", "활동 페이지", "활동 정보 구분", "관리자 업무 유형", "업무 내용",
                "관리자 아이디", "관리자 이름", "부서명", "접속지 IP", "처리 결과", "실패 사유");
        assertThat(adminRows(admin).get(0)).satisfies(row -> {
            assertThat(row.workTypeNm()).isEqualTo("다운로드");
            assertThat(row.infoSeNm()).isEqualTo("이력");
            assertThat(row.workCn()).isEqualTo("관리자 업무이력 다운로드: " + today + " ~ " + today + ", "
                    + adminSheet.getLastRowNum() + "건");
        });
        // 이력에 적힌 업무 대상자도 개인정보를 본 대상이다
        assertThat(prvcAccessHistService.selectPrvcAccessHistList(today(null, null)).content().get(0).trgtList())
                .contains("이름-workadmin(workadmin)", "이름-workuser(workuser)");

        assertThat(sheet("/api/work-hist/user/excel", today).getRow(0))
                .extracting(cell -> cell.getStringCellValue()).containsExactly(
                        "순번", "활동 일시", "활동 메뉴", "활동 페이지", "활동 정보 구분", "사용자 업무 유형", "업무 내용",
                        "계정권한", "아이디", "이름", "부서명", "접속지 IP");
        sheet("/api/access-hist/excel", today);
        assertThat(adminRows(admin).get(0).workCn()).startsWith("로그인 이력 다운로드: ");
    }

    private Sheet sheet(String path, String today) throws Exception {
        byte[] excel = mockMvc.perform(get(path).param("fromDe", today).param("toDe", today)
                .cookie(new Cookie(CookieUtil.ACCESS_TOKEN_COOKIE,
                        jwtProvider.createAccessToken(admin.getUserId(), admin.getLoginId()))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray();
        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(excel))) {
            return workbook.getSheetAt(0);
        }
    }

    @Test
    void filtersByAuthorityAndResult() throws Exception {
        send(user, post("/api/schedules"), schedule("01", "a"), 201);
        send(admin, post("/api/schedules"), schedule("01", "b"), 201);
        send(user, post("/api/depts"), "{\"deptCd\":\"X\",\"deptNm\":\"X\"}", 403);
        send(admin, post("/api/depts"), "{\"deptCd\":\"WH3\",\"deptNm\":\"검색팀\"}", 201);

        assertThat(workHistService.selectUserWorkHistList(today("USER", null)).content()).isNotEmpty()
                .allSatisfy(row -> assertThat(row.authCd()).isEqualTo("USER"));
        assertThat(workHistService.selectAdminWorkHistList(today(null, "F")).content()).isNotEmpty()
                .allSatisfy(row -> assertThat(row.prcsRsltCd()).isEqualTo("F"));
    }

    @Test
    void workHistoryApisAreAdminOnly() throws Exception {
        for (String path : List.of("/user", "/user/excel", "/admin", "/admin/excel")) {
            send(user, get("/api/work-hist" + path), null, 403);
            mockMvc.perform(get("/api/work-hist" + path)).andExpect(status().isUnauthorized());
        }
        mockMvc.perform(get("/api/work-hist/user").cookie(new Cookie(CookieUtil.ACCESS_TOKEN_COOKIE,
                        jwtProvider.createAccessToken(admin.getUserId(), admin.getLoginId()))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content").isArray());
    }

    /** 새 등록·수정·삭제 API 를 만들고 @WorkHist 를 빠뜨리면 여기서 걸린다. */
    @Test
    void everyWritingApiIsRecorded() {
        Set<String> missing = handlerMapping.getHandlerMethods().entrySet().stream()
                .filter(e -> writes(e.getKey()))
                .filter(e -> e.getValue().getBeanType().getName().startsWith("com.ldh.backend"))
                .filter(e -> !e.getValue().hasMethodAnnotation(WorkHist.class))
                .map(e -> describe(e.getKey(), e.getValue().getMethod()))
                .collect(Collectors.toSet());

        // 로그인 전에 쓰거나(로그인 이력이 맡는다), 이력을 남기는 API 자신이거나, 내 알림의 읽음 표시다
        assertThat(missing).allSatisfy(api ->
                assertThat(api).matches("(/api/auth/|/api/page-access|/api/ntcns/).*"));
    }

    private static boolean writes(RequestMappingInfo info) {
        Set<RequestMethod> methods = info.getMethodsCondition().getMethods();
        return methods.contains(RequestMethod.POST) || methods.contains(RequestMethod.PUT)
                || methods.contains(RequestMethod.DELETE) || methods.contains(RequestMethod.PATCH);
    }

    private static String describe(RequestMappingInfo info, Method method) {
        return String.join(",", info.getPatternValues()) + " " + method.getName();
    }
}
