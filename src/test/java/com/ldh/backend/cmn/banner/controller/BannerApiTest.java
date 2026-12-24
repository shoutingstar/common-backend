package com.ldh.backend.cmn.banner.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
import com.ldh.backend.cmn.banner.dto.BannerRequest;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.vo.UserVO;
import com.ldh.backend.cmn.util.CookieUtil;
import com.ldh.backend.cmn.util.JwtProvider;

import jakarta.servlet.http.Cookie;

/** 배너 등록부터 메인화면 조회까지 실제 요청으로 확인한다. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
@TestPropertySource(properties = "app.upload.root=${java.io.tmpdir}/ldh-banner-test")
@Transactional
class BannerApiTest {

    private static final byte[] PNG = { (byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 1 };
    private static final byte[] GIF = { 'G', 'I', 'F', '8', '9', 'a', 2 };
    private static final LocalDate TODAY = LocalDate.now();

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
    private Cookie user;

    @BeforeEach
    void setUp() {
        admin = login("banneradmin", "ADMIN");
        user = login("banneruser", "USER");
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

    private static BannerRequest banner(String name, int ordr, LocalDate from, LocalDate to, String useYn) {
        return new BannerRequest(name, "https://www.example.com/event", null, ordr, from, to, useYn);
    }

    private ResultActions send(Cookie who, HttpMethod method, String path, BannerRequest banner, byte[] image)
            throws Exception {
        var request = multipart(method, path).file(new MockMultipartFile("banner", "",
                MediaType.APPLICATION_JSON_VALUE, objectMapper.writeValueAsBytes(banner)));
        if (image != null) {
            // 파일명과 형식은 일부러 엉뚱하게 보낸다. 서버는 내용만 믿어야 한다.
            request.file(new MockMultipartFile("file", "../../evil.html", "text/html", image));
        }
        return mockMvc.perform(request.cookie(who));
    }

    private long create(BannerRequest banner) throws Exception {
        String body = send(admin, HttpMethod.POST, "/api/banners", banner, PNG)
                .andExpect(status().isCreated()).andReturn().getResponse()
                .getContentAsString(StandardCharsets.UTF_8);
        return ((Number) JsonPath.read(body, "$.bannerId")).longValue();
    }

    private Path imageFile(long bannerId) {
        return Path.of(uploadRoot).resolve(jdbcTemplate.queryForObject(
                "SELECT img_path FROM cmn_banner WHERE banner_id = ?", String.class, bannerId));
    }

    @Test
    void 메인화면에는_게시중인_배너만_정렬순서대로_나온다() throws Exception {
        create(banner("둘째", 2, null, null, "Y"));
        create(banner("첫째", 1, TODAY, TODAY, "Y"));
        create(banner("예정", 0, TODAY.plusDays(1), null, "Y"));
        create(banner("종료", 0, null, TODAY.minusDays(1), "Y"));
        create(banner("미사용", 0, null, null, "N"));

        mockMvc.perform(get("/api/banners/main").cookie(user))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].bannerNm", contains("첫째", "둘째")))
                .andExpect(jsonPath("$[0].linkUrl").value("https://www.example.com/event"));
        // 관리 화면에는 모두 나오고 상태가 붙는다
        mockMvc.perform(get("/api/banners").cookie(admin))
                .andExpect(jsonPath("$[*].dispSttsNm",
                        contains("게시예정", "게시종료", "미사용", "게시중", "게시중")));
    }

    @Test
    void 이미지는_내용으로_판정한_형식으로_내려준다() throws Exception {
        long id = create(banner("이미지", 1, null, null, "Y"));

        mockMvc.perform(get("/api/banners/{id}/image", id).cookie(user))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(content().bytes(PNG));
        assertThat(imageFile(id).getFileName().toString()).startsWith("banner-").endsWith(".png");
    }

    @Test
    void 게시중이_아닌_배너_이미지는_관리자만_본다() throws Exception {
        long id = create(banner("비공개", 1, TODAY.plusDays(1), null, "Y"));

        mockMvc.perform(get("/api/banners/{id}/image", id).cookie(user)).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/banners/{id}/image", id).cookie(admin)).andExpect(status().isOk());
    }

    @Test
    void 관리는_관리자만_하고_로그인하지_않으면_배너도_못_본다() throws Exception {
        BannerRequest request = banner("배너", 1, null, null, "Y");
        long id = create(request);

        mockMvc.perform(get("/api/banners").cookie(user)).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/banners/{id}", id).cookie(user)).andExpect(status().isForbidden());
        send(user, HttpMethod.POST, "/api/banners", request, PNG).andExpect(status().isForbidden());
        send(user, HttpMethod.PUT, "/api/banners/" + id, request, null).andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/banners/{id}", id).cookie(user)).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/banners/main")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/banners/{id}/image", id)).andExpect(status().isUnauthorized());
    }

    @Test
    void 이미지가_없거나_그림이_아니면_거절한다() throws Exception {
        BannerRequest request = banner("배너", 1, null, null, "Y");

        send(admin, HttpMethod.POST, "/api/banners", request, null)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("배너 이미지를 선택하세요."));
        send(admin, HttpMethod.POST, "/api/banners", request, "<svg onload=alert(1)>".getBytes())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("형식")));
    }

    @ParameterizedTest
    @ValueSource(strings = { "javascript:alert(1)", " javascript:alert(1)", "data:text/html,x", "//evil.example",
            "/\\evil.example", "www.example.com", "https://a b" })
    void 위험하거나_잘못된_링크는_거절한다(String linkUrl) throws Exception {
        send(admin, HttpMethod.POST, "/api/banners",
                new BannerRequest("배너", linkUrl, null, 1, null, null, "Y"), PNG)
                .andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "/schedule", "/", "http://example.com", "https://example.com/a?b=1&c=2#d" })
    void 링크는_비우거나_웹주소_또는_사이트_안_경로를_받는다(String linkUrl) throws Exception {
        send(admin, HttpMethod.POST, "/api/banners",
                new BannerRequest("배너", linkUrl, null, 1, null, null, "Y"), PNG)
                .andExpect(status().isCreated());
    }

    @Test
    void 종료일이_시작일보다_빠르면_거절한다() throws Exception {
        send(admin, HttpMethod.POST, "/api/banners", banner("배너", 1, TODAY, TODAY.minusDays(1), "Y"), PNG)
                .andExpect(status().isBadRequest());
    }

    /** 파일은 DB 가 확정된 뒤에 지워야 한다. 그래서 여기서만 실제로 확정하고 끝에 직접 지운다. */
    @Test
    void 이미지를_바꾸거나_배너를_지우면_옛_파일도_지운다() throws Exception {
        long id = create(banner("교체", 1, null, null, "Y"));
        Path first = imageFile(id);
        try {
            commit();
            assertThat(first).exists();

            // 이미지를 보내지 않으면 그대로 둔다
            send(admin, HttpMethod.PUT, "/api/banners/" + id, banner("이름만", 1, null, null, "N"), null)
                    .andExpect(status().isOk());
            commit();
            assertThat(imageFile(id)).isEqualTo(first).exists();

            send(admin, HttpMethod.PUT, "/api/banners/" + id, banner("이름만", 1, null, null, "Y"), GIF)
                    .andExpect(status().isOk());
            Path second = imageFile(id);
            assertThat(first).exists();
            commit();
            assertThat(first).doesNotExist();
            assertThat(second).exists();

            mockMvc.perform(delete("/api/banners/{id}", id).cookie(admin)).andExpect(status().isNoContent());
            commit();
            assertThat(second).doesNotExist();

            List<String> works = jdbcTemplate.queryForList("SELECT work_cn FROM cmn_admin_work_hist "
                    + "WHERE info_se_cd = '14' ORDER BY admin_work_hist_id", String.class);
            assertThat(works).containsExactly("배너 등록: 교체", "배너 수정: 교체 → 이름만, 사용여부 Y → N",
                    "배너 수정: 이름만, 사용여부 N → Y, 이미지 교체", "배너 삭제: 이름만");
        } finally {
            jdbcTemplate.update("DELETE FROM cmn_banner WHERE banner_id = ?", id);
            jdbcTemplate.update("DELETE FROM cmn_admin_work_hist WHERE login_id = 'banneradmin'");
            jdbcTemplate.update("DELETE FROM cmn_user WHERE login_id IN ('banneradmin', 'banneruser')");
            commit();
        }
    }

    @Test
    void 저장이_되돌려지면_올린_파일도_남지_않는다() throws Exception {
        Path file = imageFile(create(banner("취소", 1, null, null, "Y")));
        assertThat(Files.exists(file)).isTrue();

        TestTransaction.end();

        assertThat(file).doesNotExist();
    }

    private static void commit() {
        TestTransaction.flagForCommit();
        TestTransaction.end();
        TestTransaction.start();
    }
}
