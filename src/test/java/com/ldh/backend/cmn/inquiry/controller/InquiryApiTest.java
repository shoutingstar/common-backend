package com.ldh.backend.cmn.inquiry.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.transaction.TestTransaction;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.vo.UserVO;
import com.ldh.backend.cmn.util.CookieUtil;
import com.ldh.backend.cmn.util.JwtProvider;

import jakarta.servlet.http.Cookie;

/** 문의 등록부터 관리자 답변까지 실제 요청으로 확인한다. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
@TestPropertySource(properties = "app.upload.root=${java.io.tmpdir}/ldh-inquiry-test")
@Transactional
class InquiryApiTest {

    private static final byte[] PNG = { (byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 1 };
    private static final byte[] GIF = { 'G', 'I', 'F', '8', '9', 'a', 2 };
    private static final String MANAGE = "/api/inquiries/manage";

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
    @Value("${app.upload.root}")
    private String uploadRoot;

    private Cookie admin;
    private Cookie writer;
    private Cookie other;

    @BeforeEach
    void setUp() {
        admin = login("inqadmin", "ADMIN");
        writer = login("inqwriter", "USER");
        other = login("inqother", "USER");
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

    private ResultActions send(Cookie who, HttpMethod method, String path, Map<String, Object> inquiry, byte[] image)
            throws Exception {
        var request = multipart(method, path).file(new MockMultipartFile("inquiry", "",
                MediaType.APPLICATION_JSON_VALUE, objectMapper.writeValueAsBytes(inquiry)));
        if (image != null) {
            request.file(new MockMultipartFile("file", "../../evil.html", "text/html", image));
        }
        return mockMvc.perform(request.cookie(who));
    }

    private static Map<String, Object> inquiry(String title) {
        return Map.of("inqrySj", title, "inqryCn", "내용 " + title);
    }

    private long create(Cookie who, String title, byte[] image) throws Exception {
        String body = send(who, HttpMethod.POST, "/api/inquiries", inquiry(title), image)
                .andExpect(status().isCreated()).andReturn().getResponse()
                .getContentAsString(StandardCharsets.UTF_8);
        return ((Number) JsonPath.read(body, "$.inqryId")).longValue();
    }

    private ResultActions answer(Cookie who, long id, String text, String seenStatus) throws Exception {
        return mockMvc.perform(put(MANAGE + "/{id}/answer", id).cookie(who)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Map.of("answerCn", text, "prcsSttsCd", seenStatus))));
    }

    private Path imageFile(long id) {
        return Path.of(uploadRoot).resolve(jdbcTemplate.queryForObject(
                "SELECT img_path FROM cmn_inquiry WHERE inqry_id = ?", String.class, id));
    }

    @Test
    void 문의하면_관리자가_답변하고_쓴_사람이_답변을_본다() throws Exception {
        long id = create(writer, "로그인이 안 돼요", null);

        mockMvc.perform(get("/api/inquiries/{id}", id).cookie(writer))
                .andExpect(jsonPath("$.prcsSttsNm").value("답변대기"))
                .andExpect(jsonPath("$.editable").value(true));

        answer(admin, id, "다시 해 보세요", "01").andExpect(status().isOk())
                .andExpect(jsonPath("$.prcsSttsNm").value("답변완료"))
                .andExpect(jsonPath("$.answerUserNm").value("이름-inqadmin"));

        mockMvc.perform(get("/api/inquiries/{id}", id).cookie(writer))
                .andExpect(jsonPath("$.answerCn").value("다시 해 보세요"))
                .andExpect(jsonPath("$.editable").value(false))
                // 어느 관리자가 답했는지는 관리자에게만 보인다
                .andExpect(jsonPath("$.answerUserNm").value(nullValue()));

        answer(admin, id, "고친 답변", "02").andExpect(status().isOk())
                .andExpect(jsonPath("$.answerCn").value("고친 답변"));
    }

    @Test
    void 남의_문의는_없는_것으로_보인다() throws Exception {
        long id = create(writer, "비밀", PNG);

        // 관리자도 내 문의 경로로는 남의 것을 못 본다
        for (Cookie who : List.of(other, admin)) {
            mockMvc.perform(get("/api/inquiries/{id}", id).cookie(who)).andExpect(status().isNotFound());
            mockMvc.perform(get("/api/inquiries/{id}/image", id).cookie(who)).andExpect(status().isNotFound());
            send(who, HttpMethod.PUT, "/api/inquiries/" + id, inquiry("바꿈"), null)
                    .andExpect(status().isNotFound());
            mockMvc.perform(delete("/api/inquiries/{id}", id).cookie(who)).andExpect(status().isNotFound());
            mockMvc.perform(get("/api/inquiries").cookie(who)).andExpect(jsonPath("$.totalCount").value(0));
        }
        mockMvc.perform(get("/api/inquiries/{id}", id).cookie(writer))
                .andExpect(jsonPath("$.inqrySj").value("비밀"));
    }

    @Test
    void 본문에_다른_사용자를_끼워_넣어도_내_문의로_남는다() throws Exception {
        String body = send(writer, HttpMethod.POST, "/api/inquiries",
                Map.of("inqrySj", "제목", "inqryCn", "내용", "userId", 1, "prcsSttsCd", "02", "answerCn", "가짜 답변"), null)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.loginId").value("inqwriter"))
                .andExpect(jsonPath("$.answerCn").value(nullValue()))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat((String) JsonPath.read(body, "$.prcsSttsCd")).isEqualTo("01");
    }

    @Test
    void 관리_기능은_관리자만_쓰고_로그인하지_않으면_아무것도_못_쓴다() throws Exception {
        long id = create(writer, "문의", PNG);

        mockMvc.perform(get(MANAGE).cookie(writer)).andExpect(status().isForbidden());
        mockMvc.perform(get(MANAGE + "/{id}", id).cookie(writer)).andExpect(status().isForbidden());
        mockMvc.perform(get(MANAGE + "/{id}/image", id).cookie(writer)).andExpect(status().isForbidden());
        answer(writer, id, "내가 답변", "01").andExpect(status().isForbidden());
        mockMvc.perform(get("/api/inquiries")).andExpect(status().isUnauthorized());
        mockMvc.perform(get(MANAGE)).andExpect(status().isUnauthorized());
    }

    @Test
    void 답변이_달리면_고치거나_지울_수_없다() throws Exception {
        long id = create(writer, "원래 제목", null);
        answer(admin, id, "답변", "01").andExpect(status().isOk());

        send(writer, HttpMethod.PUT, "/api/inquiries/" + id, inquiry("바꾼 제목"), null)
                .andExpect(status().isConflict());
        mockMvc.perform(delete("/api/inquiries/{id}", id).cookie(writer)).andExpect(status().isConflict());
        mockMvc.perform(get("/api/inquiries/{id}", id).cookie(writer))
                .andExpect(jsonPath("$.inqrySj").value("원래 제목"));
    }

    @Test
    void 다른_관리자가_먼저_답변했으면_덮어쓰지_않는다() throws Exception {
        long id = create(writer, "문의", null);
        answer(admin, id, "먼저 쓴 답변", "01").andExpect(status().isOk());

        answer(login("inqadmin2", "ADMIN"), id, "늦은 답변", "01").andExpect(status().isConflict());

        mockMvc.perform(get(MANAGE + "/{id}", id).cookie(admin))
                .andExpect(jsonPath("$.answerCn").value("먼저 쓴 답변"));
    }

    @Test
    void 관리_목록은_답변대기부터_보이고_상태와_검색어로_찾는다() throws Exception {
        long answered = create(writer, "끝난_문의", null);
        create(writer, "기다리는 문의", null);
        create(other, "다른 사람 문의", null);
        answer(admin, answered, "답변", "01").andExpect(status().isOk());

        mockMvc.perform(get(MANAGE).cookie(admin))
                .andExpect(jsonPath("$.content[*].inqrySj", contains("다른 사람 문의", "기다리는 문의", "끝난_문의")))
                .andExpect(jsonPath("$.content[0].inqryCn").doesNotExist());
        mockMvc.perform(get(MANAGE).param("prcsSttsCd", "02").cookie(admin))
                .andExpect(jsonPath("$.content[*].inqrySj", contains("끝난_문의")));
        mockMvc.perform(get(MANAGE).param("keyword", "inqother").cookie(admin))
                .andExpect(jsonPath("$.content[*].inqrySj", contains("다른 사람 문의")));
        // _ 는 아무 글자가 아니라 글자 그대로 찾는다
        mockMvc.perform(get(MANAGE).param("keyword", "_문의").cookie(admin))
                .andExpect(jsonPath("$.content[*].inqrySj", contains("끝난_문의")));
        mockMvc.perform(get(MANAGE).param("size", "2").param("page", "2").cookie(admin))
                .andExpect(jsonPath("$.totalCount").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content.length()").value(1));
    }

    @Test
    void 제목과_내용이_없거나_그림이_아닌_파일은_거절한다() throws Exception {
        send(writer, HttpMethod.POST, "/api/inquiries", Map.of("inqrySj", " ", "inqryCn", "내용"), null)
                .andExpect(status().isBadRequest());
        send(writer, HttpMethod.POST, "/api/inquiries", Map.of("inqrySj", "제목", "inqryCn", ""), null)
                .andExpect(status().isBadRequest());
        send(writer, HttpMethod.POST, "/api/inquiries", inquiry("파일"), "<svg onload=alert(1)>".getBytes())
                .andExpect(status().isBadRequest());
        long id = create(writer, "문의", null);
        answer(admin, id, "  ", "01").andExpect(status().isBadRequest());
        answer(admin, id, "답변", "09").andExpect(status().isBadRequest());
    }

    @Test
    void 첨부_이미지는_본인과_관리자에게만_안전한_형식으로_내려준다() throws Exception {
        long id = create(writer, "캡처", PNG);

        for (var request : List.of(get("/api/inquiries/{id}/image", id).cookie(writer),
                get(MANAGE + "/{id}/image", id).cookie(admin))) {
            mockMvc.perform(request)
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.IMAGE_PNG))
                    .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                    .andExpect(header().string("Cache-Control", "no-store"))
                    .andExpect(content().bytes(PNG));
        }
        long noImage = create(writer, "글만", null);
        mockMvc.perform(get("/api/inquiries/{id}/image", noImage).cookie(writer)).andExpect(status().isNotFound());
    }

    @Test
    void 관리자가_본_것과_답변한_것이_이력에_남는다() throws Exception {
        long id = create(writer, "이력 문의", null);
        mockMvc.perform(get(MANAGE + "/{id}", id).cookie(admin)).andExpect(status().isOk());
        answer(admin, id, "비공개 답변 내용", "01").andExpect(status().isOk());

        assertThat(jdbcTemplate.queryForList(
                "SELECT trgt_info FROM cmn_prvc_access_hist WHERE login_id = 'inqadmin'", String.class))
                .containsExactly("이름-inqwriter(inqwriter)", "이름-inqwriter(inqwriter)");
        assertThat(jdbcTemplate.queryForList(
                "SELECT work_cn FROM cmn_admin_work_hist WHERE login_id = 'inqadmin'", String.class))
                .containsExactly("문의 답변: 이력 문의");
        assertThat(jdbcTemplate.queryForList(
                "SELECT work_cn FROM cmn_user_work_hist WHERE login_id = 'inqwriter'", String.class))
                .containsExactly("문의 등록: 이력 문의");
    }

    /** 파일은 DB 가 확정된 뒤에 지워야 한다. 그래서 여기서만 실제로 확정하고 끝에 직접 지운다. */
    @Test
    void 이미지를_바꾸거나_떼거나_문의를_지우면_옛_파일도_지운다() throws Exception {
        long id = create(writer, "첨부", PNG);
        try {
            Path first = imageFile(id);
            commit();
            assertThat(first).exists();

            send(writer, HttpMethod.PUT, "/api/inquiries/" + id, inquiry("글만 고침"), null).andExpect(status().isOk());
            commit();
            assertThat(imageFile(id)).isEqualTo(first).exists();

            send(writer, HttpMethod.PUT, "/api/inquiries/" + id, inquiry("교체"), GIF).andExpect(status().isOk());
            commit();
            Path second = imageFile(id);
            assertThat(first).doesNotExist();
            assertThat(second).exists();

            send(writer, HttpMethod.PUT, "/api/inquiries/" + id,
                    Map.of("inqrySj", "뗌", "inqryCn", "내용", "removeImage", true), null)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.hasImage").value(false));
            commit();
            assertThat(second).doesNotExist();

            send(writer, HttpMethod.PUT, "/api/inquiries/" + id, inquiry("다시 붙임"), PNG).andExpect(status().isOk());
            Path third = imageFile(id);
            commit();
            mockMvc.perform(delete("/api/inquiries/{id}", id).cookie(writer)).andExpect(status().isNoContent());
            commit();
            assertThat(third).doesNotExist();
        } finally {
            jdbcTemplate.update("DELETE FROM cmn_inquiry WHERE inqry_id = ?", id);
            jdbcTemplate.update("DELETE FROM cmn_user_work_hist WHERE login_id = 'inqwriter'");
            jdbcTemplate.update("DELETE FROM cmn_ntcn WHERE user_id IN"
                    + " (SELECT user_id FROM cmn_user WHERE login_id IN ('inqadmin', 'inqwriter', 'inqother'))");
            jdbcTemplate.update("DELETE FROM cmn_user WHERE login_id IN ('inqadmin', 'inqwriter', 'inqother')");
            commit();
        }
    }

    private static void commit() {
        TestTransaction.flagForCommit();
        TestTransaction.end();
        TestTransaction.start();
    }
}
