package com.ldh.backend.cmn.administcode.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.administcode.dto.LegalDong;
import com.ldh.backend.cmn.administcode.service.LegalDongClient;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.vo.UserVO;
import com.ldh.backend.cmn.util.CookieUtil;
import com.ldh.backend.cmn.util.JwtProvider;

import jakarta.servlet.http.Cookie;

/** 행정코드 API 의 접근 권한과 업무 이력을 실제 요청으로 확인한다. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
@Transactional
class AdministCodeApiTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserDAO userDAO;
    @Autowired
    private JwtProvider jwtProvider;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @MockitoBean
    private LegalDongClient legalDongClient;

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

    @Test
    void 관리자만_쓸_수_있다() throws Exception {
        Cookie user = login("zoneuser", "USER");

        mockMvc.perform(get("/api/administ-codes")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/administ-codes").cookie(user)).andExpect(status().isForbidden());
        mockMvc.perform(post("/api/administ-codes/sync").cookie(user)).andExpect(status().isForbidden());
    }

    @Test
    void 동기화하면_목록에_나오고_업무이력에_건수가_남는다() throws Exception {
        Cookie admin = login("zoneadmin", "ADMIN");
        given(legalDongClient.isConfigured()).willReturn(true);
        given(legalDongClient.fetchAll()).willReturn(
                List.of(new LegalDong("1100000000", "서울특별시", null, null)));

        mockMvc.perform(get("/api/administ-codes/codes").cookie(admin))
                .andExpect(jsonPath("$.syncAvailable").value(true))
                .andExpect(jsonPath("$.seCodes['01']").value("법정동"));
        mockMvc.perform(post("/api/administ-codes/sync").cookie(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.inserted").value(1));
        mockMvc.perform(get("/api/administ-codes").param("keyword", "서울").cookie(admin))
                .andExpect(jsonPath("$.totalCount").value(1))
                .andExpect(jsonPath("$.content[0].zoneCd").value("1100000000"));

        assertThat(jdbcTemplate.queryForObject(
                "SELECT work_cn FROM cmn_admin_work_hist WHERE info_se_cd = '13'", String.class))
                .isEqualTo("법정동코드 동기화: 법정동 1건 확인, 추가 1건, 변경 0건, 폐지 0건");
    }

    @Test
    void 코드가_숫자_열자리가_아니면_거절한다() throws Exception {
        mockMvc.perform(post("/api/administ-codes").cookie(login("zoneadmin", "ADMIN"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"zoneSeCd\":\"02\",\"zoneCd\":\"1111\",\"zoneNm\":\"시험동\"}"))
                .andExpect(status().isBadRequest());
    }
}
