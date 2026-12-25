package com.ldh.backend.cmn.code.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.transaction.TestTransaction;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ldh.backend.cmn.accesshist.util.AccessHistCode;
import com.ldh.backend.cmn.administcode.util.AdministCodeType;
import com.ldh.backend.cmn.authhist.util.AuthHistCode;
import com.ldh.backend.cmn.bbs.util.BbsCode;
import com.ldh.backend.cmn.code.util.CodeNames;
import com.ldh.backend.cmn.holiday.util.HolidayCode;
import com.ldh.backend.cmn.inquiry.util.InquiryStatus;
import com.ldh.backend.cmn.schedule.util.ScheduleCode;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.util.AccountStatusCode;
import com.ldh.backend.cmn.user.vo.UserVO;
import com.ldh.backend.cmn.util.CookieUtil;
import com.ldh.backend.cmn.util.JwtProvider;
import com.ldh.backend.cmn.workhist.util.WorkHistCode;

import jakarta.servlet.http.Cookie;

/** 공통코드와 상세코드의 등록·수정·삭제, 프로그램이 쓰는 코드의 보호를 실제 요청으로 확인한다. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
@Transactional
class CodeApiTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserDAO userDAO;
    @Autowired
    private JwtProvider jwtProvider;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private ObjectMapper objectMapper;

    private Cookie admin;
    private Cookie user;

    @BeforeEach
    void setUp() {
        admin = login("codeadmin", "ADMIN");
        user = login("codeuser", "USER");
    }

    private Cookie login(String loginId, String authCd) {
        UserVO vo = new UserVO();
        vo.setLoginId(loginId);
        vo.setUserNm("이름-" + loginId);
        vo.setPassword("$2a$10$abcdefghijklmnopqrstuv");
        vo.setEmail(loginId + "@example.com");
        vo.setEmailVrfcYn("Y");
        vo.setAuthCd(authCd);
        userDAO.insert(vo);
        return new Cookie(CookieUtil.ACCESS_TOKEN_COOKIE,
                jwtProvider.createAccessToken(vo.getUserId(), vo.getLoginId()));
    }

    private ResultActions send(Cookie who, HttpMethod method, String path, Object body) throws Exception {
        var request = request(method, path).cookie(who);
        if (body != null) {
            request.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsBytes(body));
        }
        return mockMvc.perform(request);
    }

    private static Map<String, Object> code(String codeId, String codeNm) {
        return new HashMap<>(Map.of("codeId", codeId, "codeNm", codeNm, "codeOrdr", 100, "useYn", "Y"));
    }

    private static Map<String, Object> detail(String dtlCd, String dtlNm, int order, String useYn) {
        return Map.of("dtlCd", dtlCd, "dtlNm", dtlNm, "dtlOrdr", order, "useYn", useYn);
    }

    @Test
    void 공통코드를_등록하고_그_밑에_상세코드를_등록한다() throws Exception {
        send(admin, HttpMethod.POST, "/api/codes", code("SAMPLE_SE", "게시판구분")).andExpect(status().isCreated())
                .andExpect(jsonPath("$.system").value(false))
                .andExpect(jsonPath("$.detailCnt").value(0));
        send(admin, HttpMethod.POST, "/api/codes/SAMPLE_SE/details", detail("FREE", "자유", 2, "Y"))
                .andExpect(status().isCreated());
        send(admin, HttpMethod.POST, "/api/codes/SAMPLE_SE/details", detail("NOTICE", "공지", 1, "Y"))
                .andExpect(status().isCreated());
        send(admin, HttpMethod.POST, "/api/codes/SAMPLE_SE/details", detail("OLD", "옛것", 3, "N"))
                .andExpect(status().isCreated());

        send(admin, HttpMethod.GET, "/api/codes/SAMPLE_SE/details", null)
                .andExpect(jsonPath("$[*].dtlCd", contains("NOTICE", "FREE", "OLD")));
        // 선택란에는 사용하는 것만 나온다
        send(user, HttpMethod.GET, "/api/codes/SAMPLE_SE/names", null)
                .andExpect(jsonPath("$[*].dtlNm", contains("공지", "자유")));

        send(admin, HttpMethod.PUT, "/api/codes/SAMPLE_SE/details/FREE", detail("FREE", "자유게시판", 0, "Y"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.dtlNm").value("자유게시판"));
        Map<String, Object> off = code("SAMPLE_SE", "게시판");
        off.put("useYn", "N");
        send(admin, HttpMethod.PUT, "/api/codes/SAMPLE_SE", off).andExpect(status().isOk())
                .andExpect(jsonPath("$.codeNm").value("게시판"))
                .andExpect(jsonPath("$.detailCnt").value(3));
        send(user, HttpMethod.GET, "/api/codes/SAMPLE_SE/names", null).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void 상세코드가_남은_공통코드는_지울_수_없다() throws Exception {
        send(admin, HttpMethod.POST, "/api/codes", code("SAMPLE_SE", "게시판구분")).andExpect(status().isCreated());
        send(admin, HttpMethod.POST, "/api/codes/SAMPLE_SE/details", detail("A", "가", 1, "Y"))
                .andExpect(status().isCreated());

        send(admin, HttpMethod.DELETE, "/api/codes/SAMPLE_SE", null).andExpect(status().isBadRequest());
        send(admin, HttpMethod.DELETE, "/api/codes/SAMPLE_SE/details/A", null).andExpect(status().isNoContent());
        send(admin, HttpMethod.DELETE, "/api/codes/SAMPLE_SE", null).andExpect(status().isNoContent());
        send(admin, HttpMethod.GET, "/api/codes/SAMPLE_SE/details", null).andExpect(status().isNotFound());
    }

    @Test
    void 겹치는_코드와_잘못된_코드를_거절한다() throws Exception {
        send(admin, HttpMethod.POST, "/api/codes", code("HLDY_SE", "또")).andExpect(status().isConflict());
        for (String bad : List.of("bbs", "1A", "A-B", "A/B", " ")) {
            send(admin, HttpMethod.POST, "/api/codes", code(bad, "이름")).andExpect(status().isBadRequest());
        }
        send(admin, HttpMethod.POST, "/api/codes", code("SAMPLE_SE", "게시판구분")).andExpect(status().isCreated());
        send(admin, HttpMethod.POST, "/api/codes/SAMPLE_SE/details", detail("A", "가", 1, "Y"))
                .andExpect(status().isCreated());
        send(admin, HttpMethod.POST, "/api/codes/SAMPLE_SE/details", detail("A", "나", 1, "Y"))
                .andExpect(status().isConflict());
        send(admin, HttpMethod.POST, "/api/codes/SAMPLE_SE/details", detail("B", "나", 99999, "Y"))
                .andExpect(status().isBadRequest());
        send(admin, HttpMethod.PUT, "/api/codes/SAMPLE_SE/details/A", detail("B", "가", 1, "Y"))
                .andExpect(status().isBadRequest());
        send(admin, HttpMethod.PUT, "/api/codes/SAMPLE_SE", code("OTHER", "이름")).andExpect(status().isBadRequest());
        send(admin, HttpMethod.POST, "/api/codes/NONE/details", detail("A", "가", 1, "Y"))
                .andExpect(status().isNotFound());
    }

    @Test
    void 프로그램이_쓰는_코드는_이름과_순서만_바꿀_수_있다() throws Exception {
        send(admin, HttpMethod.DELETE, "/api/codes/ACNT_STTS", null).andExpect(status().isBadRequest());
        send(admin, HttpMethod.DELETE, "/api/codes/ACNT_STTS/details/01", null).andExpect(status().isBadRequest());
        send(admin, HttpMethod.POST, "/api/codes/ACNT_STTS/details", detail("06", "휴면", 6, "Y"))
                .andExpect(status().isBadRequest());
        send(admin, HttpMethod.PUT, "/api/codes/ACNT_STTS/details/01", detail("01", "정상", 1, "N"))
                .andExpect(status().isBadRequest());
        Map<String, Object> off = code("ACNT_STTS", "계정상태");
        off.put("useYn", "N");
        send(admin, HttpMethod.PUT, "/api/codes/ACNT_STTS", off).andExpect(status().isBadRequest());

        send(admin, HttpMethod.PUT, "/api/codes/ACNT_STTS/details/01", detail("01", "사용중", 9, "Y"))
                .andExpect(status().isOk());
    }

    @Test
    void 시스템코드_표시는_본문에_끼워_넣어도_버려진다() throws Exception {
        Map<String, Object> body = code("SAMPLE_SE", "게시판구분");
        body.put("sysYn", "Y");
        body.put("system", true);
        send(admin, HttpMethod.POST, "/api/codes", body).andExpect(jsonPath("$.system").value(false));
    }

    @Test
    void 이름_조회_말고는_관리자만_쓴다() throws Exception {
        send(user, HttpMethod.GET, "/api/codes/INQRY_STTS/names", null).andExpect(status().isOk());
        send(user, HttpMethod.GET, "/api/codes", null).andExpect(status().isForbidden());
        send(user, HttpMethod.GET, "/api/codes/INQRY_STTS/details", null).andExpect(status().isForbidden());
        send(user, HttpMethod.POST, "/api/codes", code("SAMPLE_SE", "이름")).andExpect(status().isForbidden());
        send(user, HttpMethod.PUT, "/api/codes/INQRY_STTS/details/01", detail("01", "이름", 1, "Y"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/codes/INQRY_STTS/names")).andExpect(status().isUnauthorized());
    }

    /** 이름은 DB 가 확정된 뒤에 갈아 끼운다. 그래서 여기서만 실제로 확정하고 끝에 되돌린다. */
    @Test
    void 이름과_순서를_바꾸면_다른_화면에_바로_나온다() throws Exception {
        try {
            send(admin, HttpMethod.PUT, "/api/codes/ACNT_STTS/details/01", detail("01", "이용중", 9, "Y"))
                    .andExpect(status().isOk());
            assertThat(AccountStatusCode.name("01")).isEqualTo("정상");
            commit();

            assertThat(AccountStatusCode.name("01")).isEqualTo("이용중");
            assertThat(AccountStatusCode.codes().keySet()).containsExactly("02", "03", "04", "05", "01");
            send(admin, HttpMethod.GET, "/api/users/accounts?loginId=codeadmin", null)
                    .andExpect(jsonPath("$..acntSttsNm", hasItem("이용중")));
        } finally {
            send(admin, HttpMethod.PUT, "/api/codes/ACNT_STTS/details/01", detail("01", "정상", 1, "Y"));
            jdbcTemplate.update("UPDATE cmn_code_detail SET upd_dt = NULL");
            jdbcTemplate.update("DELETE FROM cmn_admin_work_hist WHERE login_id = 'codeadmin'");
            jdbcTemplate.update("DELETE FROM cmn_prvc_access_hist WHERE login_id = 'codeadmin'");
            jdbcTemplate.update("DELETE FROM cmn_user WHERE login_id IN ('codeadmin', 'codeuser')");
            commit();
        }
        assertThat(AccountStatusCode.name("01")).isEqualTo("정상");
    }

    private static void commit() {
        TestTransaction.flagForCommit();
        TestTransaction.end();
        TestTransaction.start();
    }

    /** 자바에만 있으면 이름 대신 코드값이 화면에 나오고, DB 에만 있으면 고를 수는 있는데 거절당한다. */
    @Test
    void 자바의_코드값과_DB의_시스템코드가_똑같다() {
        Map<String, Set<String>> inJava = Map.ofEntries(
                Map.entry("HLDY_SE", constants(HolidayCode.class, "SE_")),
                Map.entry("SCHDL_SE", constants(ScheduleCode.class, "SE_")),
                Map.entry("ZONE_SE", constants(AdministCodeType.class, "SE_")),
                Map.entry(CodeNames.SRC_SE, constants(AdministCodeType.class, "SRC_")),
                Map.entry("ACNT_STTS", constants(AccountStatusCode.class, "")),
                Map.entry("APRV_RSLT", constants(AuthHistCode.class, "APRV_")),
                Map.entry("INQRY_STTS", constants(InquiryStatus.class, "")),
                Map.entry(CodeNames.RSLT, Set.of(AccessHistCode.RSLT_SUCCESS, AccessHistCode.RSLT_FAIL)),
                Map.entry("VRFC_STEP", constants(AccessHistCode.class, "STEP_")),
                Map.entry("PRVC_PRCS_TYPE", constants(AccessHistCode.class, "PRCS_")),
                Map.entry("WORK_INFO_SE", constants(WorkHistCode.class, "INFO_")),
                Map.entry("WORK_TYPE", constants(WorkHistCode.class, "TYPE_")),
                Map.entry("BBS_SE", constants(BbsCode.class, "SE_")),
                Map.entry("NTC_TY", constants(BbsCode.class, "TY_")));

        Map<String, Set<String>> inDb = jdbcTemplate.queryForList(
                "SELECT d.code_id, d.dtl_cd FROM cmn_code c JOIN cmn_code_detail d ON d.code_id = c.code_id"
                        + " WHERE c.sys_yn = 'Y'").stream()
                .collect(Collectors.groupingBy(row -> (String) row.get("CODE_ID"),
                        Collectors.mapping(row -> (String) row.get("DTL_CD"), Collectors.toSet())));

        assertThat(inDb).isEqualTo(inJava);
        assertThat(constants(HolidayCode.class, "SRC_")).isEqualTo(inJava.get(CodeNames.SRC_SE));
    }

    /** 공개된 문자열 상수 중 이름이 prefix 로 시작하는 것들의 값. */
    private static Set<String> constants(Class<?> type, String prefix) {
        return Arrays.stream(type.getDeclaredFields())
                .filter(field -> Modifier.isPublic(field.getModifiers()) && field.getType() == String.class
                        && field.getName().startsWith(prefix))
                .map(field -> {
                    try {
                        return (String) field.get(null);
                    } catch (IllegalAccessException e) {
                        throw new IllegalStateException(e);
                    }
                })
                .collect(Collectors.toSet());
    }

    @Test
    void 등록한_일이_관리자_업무이력에_남는다() throws Exception {
        send(admin, HttpMethod.POST, "/api/codes", code("SAMPLE_SE", "게시판구분")).andExpect(status().isCreated());
        send(admin, HttpMethod.POST, "/api/codes/SAMPLE_SE/details", detail("A", "가", 1, "Y"))
                .andExpect(status().isCreated());

        assertThat(jdbcTemplate.queryForList(
                "SELECT work_cn FROM cmn_admin_work_hist WHERE login_id = 'codeadmin' ORDER BY 1", String.class))
                .containsExactlyInAnyOrder("공통코드 등록: 게시판구분(SAMPLE_SE)",
                        "상세코드 등록: 게시판구분(SAMPLE_SE) - 가(A)");
    }
}
