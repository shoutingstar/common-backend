package com.ldh.backend.cmn.stplat.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ldh.backend.cmn.login.dao.EmailAuthDAO;
import com.ldh.backend.cmn.login.util.EmailAuthPurpose;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.vo.UserVO;
import com.ldh.backend.cmn.util.CookieUtil;
import com.ldh.backend.cmn.util.JwtProvider;

import jakarta.servlet.http.Cookie;

/** 약관 버전 관리와 동의 기록, 재동의를 실제 요청으로 확인한다. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
@Transactional
class StplatApiTest {

    private static final String API = "/api/stplats";
    private static final String SEED = "필수정보 수집·이용 동의";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserDAO userDAO;
    @Autowired
    private EmailAuthDAO emailAuthDAO;
    @Autowired
    private JwtProvider jwtProvider;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private SqlSessionTemplate sqlSession;
    @Autowired
    private ObjectMapper objectMapper;

    private Cookie admin;
    private Cookie user;
    /** schema.sql 이 넣어 둔 첫 약관 */
    private long seedId;

    @BeforeEach
    void setUp() {
        admin = login("stpadmin", "ADMIN");
        user = login("stpuser", "USER");
        seedId = idOf(SEED, 1);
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
        var request = request(method, path);
        if (who != null) {
            request.cookie(who);
        }
        if (body != null) {
            request.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsBytes(body));
        }
        return mockMvc.perform(request);
    }

    private static Map<String, Object> stplat(Long group, String name, boolean esntl, LocalDate aplcDe) {
        Map<String, Object> body = new HashMap<>();
        body.put("frstStplatId", group);
        body.put("stplatNm", name);
        body.put("stplatCn", name + " 내용");
        body.put("esntl", esntl);
        body.put("aplcDe", aplcDe.toString());
        return body;
    }

    private void create(Long group, String name, boolean esntl, LocalDate aplcDe) throws Exception {
        send(admin, HttpMethod.POST, API, stplat(group, name, esntl, aplcDe)).andExpect(status().isCreated())
                // 화면은 201 의 본문을 JSON 으로 읽는다. 비우면 저장하고도 오류가 뜬다.
                .andExpect(jsonPath("$.stplatNm").value(name));
    }

    private void agree(Cookie who, int expected, Long... ids) throws Exception {
        send(who, HttpMethod.POST, API + "/agree", Map.of("agreedStplatIds", List.of(ids)))
                .andExpect(status().is(expected));
    }

    private ResultActions pending(Cookie who) throws Exception {
        return send(who, HttpMethod.GET, API + "/pending", null).andExpect(status().isOk());
    }

    private long idOf(String name, int verNo) {
        return jdbcTemplate.queryForObject("SELECT stplat_id FROM cmn_stplat WHERE stplat_nm = ? AND ver_no = ?",
                Long.class, name, verNo);
    }

    private static LocalDate today() {
        return LocalDate.now();
    }

    @Test
    void 관리는_관리자만_하고_가입할_약관은_로그인_없이_본다() throws Exception {
        send(null, HttpMethod.GET, API + "/current", null).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].stplatNm", contains(SEED)))
                .andExpect(jsonPath("$[0].stplatCn", containsString("1. 수집하는 항목\n아이디")));
        send(null, HttpMethod.GET, API, null).andExpect(status().isUnauthorized());
        send(null, HttpMethod.GET, API + "/pending", null).andExpect(status().isUnauthorized());
        send(null, HttpMethod.POST, API + "/agree", Map.of()).andExpect(status().isUnauthorized());

        send(user, HttpMethod.GET, API, null).andExpect(status().isForbidden());
        send(user, HttpMethod.GET, API + "/" + seedId, null).andExpect(status().isForbidden());
        send(user, HttpMethod.GET, API + "/agrees", null).andExpect(status().isForbidden());
        send(user, HttpMethod.POST, API, stplat(null, "약관", true, today())).andExpect(status().isForbidden());
        send(user, HttpMethod.PUT, API + "/" + seedId + "/use", Map.of("useYn", "N")).andExpect(status().isForbidden());
    }

    @Test
    void 필수_약관에_동의할_때까지_묻고_동의하면_더_묻지_않는다() throws Exception {
        pending(user).andExpect(jsonPath("$[*].stplatNm", contains(SEED)));
        agree(user, 400);
        agree(user, 400, 999999L);
        pending(user).andExpect(jsonPath("$", hasSize(1)));

        agree(user, 204, seedId);
        pending(user).andExpect(jsonPath("$", hasSize(0)));
        // 두 번 눌러도 한 번만 남는다
        agree(user, 204, seedId);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM cmn_stplat_agre WHERE login_id = 'stpuser'", Integer.class)).isEqualTo(1);
        // 다른 사람에게는 그대로 묻는다
        pending(admin).andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void 새_버전이_시행되면_다시_묻는다() throws Exception {
        agree(user, 204, seedId);
        create(seedId, SEED, true, today().plusDays(1));
        pending(user).andExpect(jsonPath("$", hasSize(0)));
        send(null, HttpMethod.GET, API + "/current", null).andExpect(jsonPath("$[0].verNo").value(1));

        long v2 = idOf(SEED, 2);
        jdbcTemplate.update("UPDATE cmn_stplat SET aplc_de = ? WHERE stplat_id = ?", today(), v2);
        // 테스트는 한 트랜잭션이라 앞에서 읽은 약관이 MyBatis 세션에 남아 있다. 직접 고쳤으니 비운다.
        sqlSession.clearCache();
        pending(user).andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].verNo").value(2));
        // 옛 버전 화면을 열어 둔 채 동의하면 받지 않는다
        agree(user, 400, seedId);
        agree(user, 204, v2);
        pending(user).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void 선택_약관은_한_번만_묻고_그것만으로는_막지_않는다() throws Exception {
        create(null, "소식 받기", false, today());
        long optional = idOf("소식 받기", 1);
        pending(user).andExpect(jsonPath("$[*].stplatNm", contains(SEED, "소식 받기")));

        agree(user, 204, seedId);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT agre_yn FROM cmn_stplat_agre WHERE login_id = 'stpuser' AND stplat_id = ?",
                String.class, optional)).isEqualTo("N");
        pending(user).andExpect(jsonPath("$", hasSize(0)));

        create(null, "행사 안내", false, today());
        pending(user).andExpect(jsonPath("$", hasSize(0)));
    }

    /** 동의한 글이 나중에 달라지면 무엇에 동의했는지 알 수 없다. */
    @Test
    void 시행한_버전은_고치거나_지울_수_없다() throws Exception {
        send(admin, HttpMethod.PUT, API + "/" + seedId, stplat(null, "바꿈", true, today().plusDays(1)))
                .andExpect(status().isBadRequest());
        send(admin, HttpMethod.DELETE, API + "/" + seedId, null).andExpect(status().isBadRequest());

        create(seedId, SEED, true, today().plusDays(3));
        long v2 = idOf(SEED, 2);
        // 시행 전 버전은 하나만 둔다
        send(admin, HttpMethod.POST, API, stplat(seedId, SEED, true, today().plusDays(5)))
                .andExpect(status().isBadRequest());
        send(admin, HttpMethod.PUT, API + "/" + v2, stplat(null, "이름 바꿈", false, today().plusDays(4)))
                .andExpect(status().isNoContent());
        send(admin, HttpMethod.GET, API + "/" + v2, null)
                .andExpect(jsonPath("$.stplatNm").value("이름 바꿈"))
                .andExpect(jsonPath("$.esntl").value(false))
                .andExpect(jsonPath("$.verNo").value(2));
        send(admin, HttpMethod.DELETE, API + "/" + v2, null).andExpect(status().isNoContent());
        send(admin, HttpMethod.GET, API + "/" + v2, null).andExpect(status().isNotFound());
    }

    @Test
    void 지난_시행일과_같은_이름과_없는_약관을_거절한다() throws Exception {
        send(admin, HttpMethod.POST, API, stplat(null, "약관", true, today().minusDays(1)))
                .andExpect(status().isBadRequest());
        send(admin, HttpMethod.POST, API, stplat(null, SEED, true, today())).andExpect(status().isConflict());
        send(admin, HttpMethod.POST, API, stplat(999999L, "약관", true, today())).andExpect(status().isNotFound());
        create(seedId, SEED, true, today());
        // 둘째 버전의 번호로는 새 버전을 더할 수 없다
        send(admin, HttpMethod.POST, API, stplat(idOf(SEED, 2), SEED, true, today()))
                .andExpect(status().isNotFound());
        send(admin, HttpMethod.POST, API, stplat(null, " ", true, today())).andExpect(status().isBadRequest());
    }

    @Test
    void 목록에_버전마다_상태와_동의한_사람_수가_나온다() throws Exception {
        agree(user, 204, seedId);
        create(seedId, SEED, true, today());
        create(seedId, SEED, true, today().plusDays(1));

        send(admin, HttpMethod.GET, API, null).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].verNo", contains(3, 2, 1)))
                .andExpect(jsonPath("$[*].sttsNm", contains("시행 예정", "시행 중", "지난 버전")))
                .andExpect(jsonPath("$[*].editable", contains(true, false, false)))
                .andExpect(jsonPath("$[*].latest", contains(true, false, false)))
                .andExpect(jsonPath("$[*].agreCnt", contains(0, 0, 1)))
                .andExpect(jsonPath("$[0].stplatCn").doesNotExist());
    }

    @Test
    void 사용을_중지하면_모든_버전이_멈추고_묻지_않는다() throws Exception {
        create(seedId, SEED, true, today());
        send(admin, HttpMethod.PUT, API + "/" + idOf(SEED, 2) + "/use", Map.of("useYn", "N"))
                .andExpect(status().isNoContent());
        send(admin, HttpMethod.GET, API, null)
                .andExpect(jsonPath("$[*].sttsNm", contains("사용 중지", "사용 중지")));
        pending(user).andExpect(jsonPath("$", hasSize(0)));
        send(null, HttpMethod.GET, API + "/current", null).andExpect(jsonPath("$", hasSize(0)));

        send(admin, HttpMethod.PUT, API + "/" + seedId + "/use", Map.of("useYn", "Y"))
                .andExpect(status().isNoContent());
        pending(user).andExpect(jsonPath("$[0].verNo").value(2));
        send(admin, HttpMethod.PUT, API + "/" + seedId + "/use", Map.of("useYn", "X"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void 가입할_때_필수_약관에_동의해야_하고_기록이_남는다() throws Exception {
        create(null, "소식 받기", false, today());
        String email = "stpnew@example.com";
        send(null, HttpMethod.POST, "/api/auth/email/send", Map.of("email", email, "purpose", "SIGNUP"))
                .andExpect(status().isNoContent());
        String code = emailAuthDAO.selectLatestByEmail(email, EmailAuthPurpose.SIGNUP).orElseThrow().getVrfcCd();
        send(null, HttpMethod.POST, "/api/auth/email/verify",
                Map.of("email", email, "code", code, "purpose", "SIGNUP")).andExpect(status().isNoContent());

        Map<String, Object> signup = new HashMap<>(Map.of("loginId", "stpnew", "userNm", "신청자",
                "password", "UserPw!2026", "passwordConfirm", "UserPw!2026", "email", email,
                "mobileNo", "010-1234-5678", "zipCd", "06236", "addr", "서울", "addrDetail", "101호"));
        signup.put("chrgWork", "급여");
        signup.put("aplyAuthCd", "USER");
        signup.put("agreedStplatIds", List.of(seedId));
        send(null, HttpMethod.POST, "/api/auth/signup", signup).andExpect(status().isCreated());

        assertThat(jdbcTemplate.queryForList("SELECT s.stplat_nm || ':' || a.agre_yn FROM cmn_stplat_agre a"
                + " JOIN cmn_stplat s ON s.stplat_id = a.stplat_id WHERE a.login_id = 'stpnew' ORDER BY 1",
                String.class)).containsExactly("소식 받기:N", SEED + ":Y");
    }

    @Test
    void 동의_이력을_기간과_약관과_이름으로_찾고_조회가_기록된다() throws Exception {
        create(null, "소식 받기", false, today());
        agree(user, 204, seedId);
        agree(admin, 204, seedId, idOf("소식 받기", 1));

        send(admin, HttpMethod.GET, API + "/agrees?keyword=stpuser", null).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCount").value(2))
                .andExpect(jsonPath("$.content[0].userNm").value("이름-stpuser"));
        send(admin, HttpMethod.GET, API + "/agrees?stplatId=" + idOf("소식 받기", 1), null)
                .andExpect(jsonPath("$.content[*].agreed", contains(true, false)));
        send(admin, HttpMethod.GET, API + "/agrees?toDe=" + today().minusDays(1), null)
                .andExpect(jsonPath("$.totalCount").value(0));
        // _ 는 아무 글자가 아니라 글자 그대로 찾는다
        send(admin, HttpMethod.GET, API + "/agrees?keyword=stp_ser", null)
                .andExpect(jsonPath("$.totalCount").value(0));

        assertThat(jdbcTemplate.queryForList(
                "SELECT page_nm FROM cmn_prvc_access_hist WHERE login_id = 'stpadmin'", String.class))
                .hasSize(4).containsOnly("약관관리");
    }

    @Test
    void 관리와_동의가_업무이력에_남는다() throws Exception {
        create(seedId, SEED, true, today());
        agree(user, 204, idOf(SEED, 2));

        assertThat(jdbcTemplate.queryForList(
                "SELECT work_cn FROM cmn_admin_work_hist WHERE login_id = 'stpadmin'", String.class))
                .containsExactly("약관 등록: " + SEED + " v2");
        assertThat(jdbcTemplate.queryForList("SELECT page_nm || ' / ' || work_cn FROM cmn_user_work_hist"
                + " WHERE login_id = 'stpuser'", String.class))
                .containsExactly("약관 동의 / 약관 동의: " + SEED + " v2");
    }
}
