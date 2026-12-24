package com.ldh.backend.cmn.ntcn.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import com.ldh.backend.cmn.authhist.service.EgovUseAplyHistService;
import com.ldh.backend.cmn.ntcn.service.EgovNtcnService;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.vo.UserVO;
import com.ldh.backend.cmn.util.CookieUtil;
import com.ldh.backend.cmn.util.JwtProvider;

import jakarta.servlet.http.Cookie;

/** 알릴 일이 생겼을 때 받아야 할 사람에게만 가는지, 읽음 처리가 본인 것만 바꾸는지 본다. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
@Transactional
class NtcnApiTest {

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
    @Autowired
    private EgovNtcnService ntcnService;
    @Autowired
    private EgovUseAplyHistService useAplyHistService;

    private UserVO admin;
    private UserVO otherAdmin;
    private UserVO user;
    private UserVO otherUser;

    @BeforeEach
    void setUp() {
        admin = insertUser("ntcnadmin", "ADMIN");
        otherAdmin = insertUser("ntcnadmin2", "ADMIN");
        user = insertUser("ntcnuser", "USER");
        otherUser = insertUser("ntcnuser2", "USER");
    }

    private UserVO insertUser(String loginId, String authCd) {
        UserVO vo = new UserVO();
        vo.setLoginId(loginId);
        vo.setUserNm("이름-" + loginId);
        vo.setPassword("not-used");
        vo.setEmail(loginId + "@example.com");
        vo.setEmailVrfcYn("Y");
        vo.setAuthCd(authCd);
        userDAO.insert(vo);
        return vo;
    }

    private Cookie cookie(UserVO who) {
        return new Cookie(CookieUtil.ACCESS_TOKEN_COOKIE,
                jwtProvider.createAccessToken(who.getUserId(), who.getLoginId()));
    }

    private ResultActions list(UserVO who) throws Exception {
        return mockMvc.perform(get("/api/ntcns").cookie(cookie(who))).andExpect(status().isOk());
    }

    private long firstId(UserVO who) throws Exception {
        String body = list(who).andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return ((Number) JsonPath.read(body, "$.items[0].ntcnId")).longValue();
    }

    private long inquire(UserVO who, String title) throws Exception {
        String body = mockMvc.perform(multipart("/api/inquiries").file(new MockMultipartFile("inquiry", "",
                        MediaType.APPLICATION_JSON_VALUE,
                        objectMapper.writeValueAsBytes(Map.of("inqrySj", title, "inqryCn", "내용"))))
                        .cookie(cookie(who)))
                .andExpect(status().isCreated()).andReturn().getResponse()
                .getContentAsString(StandardCharsets.UTF_8);
        return ((Number) JsonPath.read(body, "$.inqryId")).longValue();
    }

    private ResultActions answer(UserVO who, long inqryId, String seenStatus) throws Exception {
        return mockMvc.perform(put("/api/inquiries/manage/{id}/answer", inqryId).cookie(cookie(who))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Map.of("answerCn", "답변", "prcsSttsCd", seenStatus))));
    }

    @Test
    void 로그인해야_본다() throws Exception {
        mockMvc.perform(get("/api/ntcns")).andExpect(status().isUnauthorized());
        mockMvc.perform(put("/api/ntcns/1/read")).andExpect(status().isUnauthorized());
        mockMvc.perform(put("/api/ntcns/read-all?lastNtcnId=1")).andExpect(status().isUnauthorized());
    }

    @Test
    void 문의가_등록되면_관리자_모두에게_답변이_달리면_쓴_사람에게만_간다() throws Exception {
        long inqryId = inquire(user, "로그인이 안 돼요");

        for (UserVO manager : new UserVO[] { admin, otherAdmin }) {
            list(manager).andExpect(jsonPath("$.unreadCnt").value(1))
                    .andExpect(jsonPath("$.items[0].ntcnSj").value("새 문의가 등록되었습니다."))
                    .andExpect(jsonPath("$.items[0].ntcnCn").value("로그인이 안 돼요"))
                    .andExpect(jsonPath("$.items[0].linkUrl").value("/system/inquiry"))
                    .andExpect(jsonPath("$.items[0].read").value(false));
        }
        list(user).andExpect(jsonPath("$.items", hasSize(0)));

        // 답변이 받아들여지지 않으면 알리지 않는다
        answer(admin, inqryId, "02").andExpect(status().isConflict());
        list(user).andExpect(jsonPath("$.items", hasSize(0)));

        answer(admin, inqryId, "01").andExpect(status().isOk());
        answer(admin, inqryId, "02").andExpect(status().isOk());
        list(user).andExpect(jsonPath("$.unreadCnt").value(2))
                .andExpect(jsonPath("$.items[*].ntcnSj",
                        contains("문의 답변이 수정되었습니다.", "문의에 답변이 달렸습니다.")))
                .andExpect(jsonPath("$.items[0].linkUrl").value("/inquiry"));
        list(otherUser).andExpect(jsonPath("$.items", hasSize(0)));
    }

    @Test
    void 자기가_한_일은_자기에게_알리지_않는다() throws Exception {
        long inqryId = inquire(admin, "관리자의 문의");
        answer(admin, inqryId, "01").andExpect(status().isOk());

        list(admin).andExpect(jsonPath("$.items", hasSize(0)));
        list(otherAdmin).andExpect(jsonPath("$.items", hasSize(1)));
    }

    @Test
    void 이용_신청은_정상_계정인_관리자에게만_가고_신청자가_누구인지는_적지_않는다() throws Exception {
        jdbcTemplate.update("UPDATE cmn_user SET acnt_stts_cd = '03' WHERE user_id = ?", otherAdmin.getUserId());

        useAplyHistService.insertUseAply(user.getUserId(), "USER", "127.0.0.1");

        String body = list(admin).andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].ntcnSj").value("승인을 기다리는 이용 신청이 있습니다."))
                .andExpect(jsonPath("$.items[0].linkUrl").value("/system/auth-hist"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(body).doesNotContain("ntcnuser");
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM cmn_ntcn WHERE user_id = ?", Integer.class,
                otherAdmin.getUserId())).isZero();
    }

    @Test
    void 관리자가_아니게_되면_관리자_화면의_알림은_보이지_않는다() throws Exception {
        ntcnService.insertNtcn(user.getUserId(), "관리자 알림", null, "/system/inquiry");
        ntcnService.insertNtcn(user.getUserId(), "내 알림", null, "/inquiry");

        list(user).andExpect(jsonPath("$.unreadCnt").value(1))
                .andExpect(jsonPath("$.items[*].ntcnSj", contains("내 알림")));
    }

    @Test
    void 읽으면_안_읽은_수가_줄고_남의_알림은_404_다() throws Exception {
        ntcnService.insertNtcn(user.getUserId(), "첫째", null, "/inquiry");
        ntcnService.insertNtcn(user.getUserId(), "둘째", null, "/inquiry");
        long id = firstId(user);

        mockMvc.perform(put("/api/ntcns/{id}/read", id).cookie(cookie(otherUser))).andExpect(status().isNotFound());
        list(user).andExpect(jsonPath("$.unreadCnt").value(2));

        // 두 번 눌러도 괜찮다
        for (int i = 0; i < 2; i++) {
            mockMvc.perform(put("/api/ntcns/{id}/read", id).cookie(cookie(user))).andExpect(status().isOk())
                    .andExpect(jsonPath("$.unreadCnt").value(1))
                    .andExpect(jsonPath("$.items[*].read", contains(true, false)));
        }
    }

    @Test
    void 모두_읽음은_화면에_보이던_것까지만_내_것만_바꾼다() throws Exception {
        ntcnService.insertNtcn(otherUser.getUserId(), "남의 것", null, "/inquiry");
        ntcnService.insertNtcn(user.getUserId(), "첫째", null, "/inquiry");
        ntcnService.insertNtcn(user.getUserId(), "둘째", null, "/inquiry");
        long seen = firstId(user);
        ntcnService.insertNtcn(user.getUserId(), "그 사이 온 것", null, "/inquiry");

        mockMvc.perform(put("/api/ntcns/read-all").param("lastNtcnId", String.valueOf(seen)).cookie(cookie(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCnt").value(1))
                .andExpect(jsonPath("$.items[*].read", contains(false, true, true)));
        list(otherUser).andExpect(jsonPath("$.unreadCnt").value(1));
    }

    @Test
    void 최근_스무_건만_내려_주고_안_읽은_수는_전부_센다() throws Exception {
        for (int i = 1; i <= 21; i++) {
            ntcnService.insertNtcn(user.getUserId(), "알림 " + i, null, "/inquiry");
        }
        list(user).andExpect(jsonPath("$.unreadCnt").value(21))
                .andExpect(jsonPath("$.items", hasSize(20)))
                .andExpect(jsonPath("$.items[0].ntcnSj").value("알림 21"));
    }
}
