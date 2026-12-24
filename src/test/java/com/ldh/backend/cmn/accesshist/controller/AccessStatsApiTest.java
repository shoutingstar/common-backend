package com.ldh.backend.cmn.accesshist.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.vo.UserVO;
import com.ldh.backend.cmn.util.CookieUtil;
import com.ldh.backend.cmn.util.JwtProvider;

import jakarta.servlet.http.Cookie;

/** 접속통계. 다른 테스트의 기록과 섞이지 않게 지난 날짜(2020년)에 이력을 넣고 센다. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
@Transactional
class AccessStatsApiTest {

    private static final String LOGIN = "/api/access-stats/login";
    private static final String PAGE = "/api/access-stats/page";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserDAO userDAO;
    @Autowired
    private JwtProvider jwtProvider;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Cookie admin;
    private Cookie user;

    @BeforeEach
    void setUp() {
        admin = login("statadmin", "ADMIN");
        user = login("statuser", "USER");

        loginHist(1L, "2020-03-01", 0, "S");
        loginHist(1L, "2020-03-01", 9, "S");
        loginHist(2L, "2020-03-01", 9, "S");
        loginHist(null, "2020-03-01", 9, "F");
        loginHist(1L, "2020-03-03", 23, "S");
        loginHist(1L, "2020-04-10", 9, "F");
    }

    private Cookie login(String loginId, String authCd) {
        UserVO vo = new UserVO();
        vo.setLoginId(loginId);
        vo.setUserNm("이름-" + loginId);
        vo.setPassword("not-used");
        vo.setEmail(loginId + "@example.com");
        vo.setEmailVrfcYn("Y");
        vo.setAuthCd(authCd);
        userDAO.insert(vo);
        return new Cookie(CookieUtil.ACCESS_TOKEN_COOKIE,
                jwtProvider.createAccessToken(vo.getUserId(), vo.getLoginId()));
    }

    private static OffsetDateTime at(String date, int hour) {
        return LocalDate.parse(date).atTime(hour, 30).atZone(ZoneId.systemDefault()).toOffsetDateTime();
    }

    private void loginHist(Long userId, String date, int hour, String rslt) {
        jdbcTemplate.update("INSERT INTO cmn_access_hist (user_id, login_id, login_dt, login_rslt_cd)"
                + " VALUES (?, ?, ?, ?)", userId, "id" + userId, at(date, hour), rslt);
    }

    private void pageHist(long userId, String date, String url, String name, String rslt) {
        jdbcTemplate.update("INSERT INTO cmn_page_access_hist"
                + " (access_dt, menu_nm, page_nm, page_url, user_id, login_id, access_rslt_cd)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?)", at(date, 9), name, name, url, userId, "id" + userId, rslt);
    }

    private ResultActions send(Cookie who, String url) throws Exception {
        return mockMvc.perform(who == null ? get(url) : get(url).cookie(who));
    }

    private ResultActions ok(String url) throws Exception {
        return send(admin, url).andExpect(status().isOk());
    }

    private static String period(String from, String to) {
        return "fromDe=" + from + "&toDe=" + to;
    }

    @Test
    void 관리자만_본다() throws Exception {
        String period = "?" + period("2020-03-01", "2020-03-02");
        for (String url : new String[] { LOGIN, LOGIN + "/excel", PAGE, PAGE + "/excel" }) {
            send(null, url + period).andExpect(status().isUnauthorized());
            send(user, url + period).andExpect(status().isForbidden());
        }
    }

    /** 첫날 0시와 마지막 날 23시 기록이 제 날짜에 들어가고, 기록이 없는 날도 0 으로 나온다. */
    @Test
    void 일별로_센다() throws Exception {
        ok(LOGIN + "?unit=DAY&" + period("2020-03-01", "2020-03-03"))
                .andExpect(jsonPath("$.rows[*].label", contains("2020-03-01", "2020-03-02", "2020-03-03")))
                .andExpect(jsonPath("$.rows[*].successCnt", contains(3, 0, 1)))
                .andExpect(jsonPath("$.rows[*].failCnt", contains(1, 0, 0)))
                .andExpect(jsonPath("$.rows[*].userCnt", contains(2, 0, 1)))
                .andExpect(jsonPath("$.successCnt").value(4))
                .andExpect(jsonPath("$.failCnt").value(1))
                // 이틀 모두 접속한 사람은 한 명으로 센다
                .andExpect(jsonPath("$.userCnt").value(2));
    }

    @Test
    void 월별로_센다() throws Exception {
        ok(LOGIN + "?unit=MONTH&" + period("2020-02-15", "2020-04-30"))
                .andExpect(jsonPath("$.rows[*].label", contains("2020-02", "2020-03", "2020-04")))
                .andExpect(jsonPath("$.rows[*].successCnt", contains(0, 4, 0)))
                .andExpect(jsonPath("$.rows[*].failCnt", contains(0, 1, 1)));
    }

    @Test
    void 시간대별로_기간_전체를_합친다() throws Exception {
        ok(LOGIN + "?unit=HOUR&" + period("2020-03-01", "2020-04-30"))
                .andExpect(jsonPath("$.rows", hasSize(24)))
                .andExpect(jsonPath("$.rows[0].label").value("00시"))
                .andExpect(jsonPath("$.rows[0].successCnt").value(1))
                .andExpect(jsonPath("$.rows[9].successCnt").value(2))
                .andExpect(jsonPath("$.rows[9].failCnt").value(2))
                .andExpect(jsonPath("$.rows[23].successCnt").value(1));
    }

    @Test
    void 기간이_없거나_뒤집혔거나_너무_길면_거절한다() throws Exception {
        for (String query : new String[] { "", "?fromDe=2020-03-01", "?" + period("2020-03-02", "2020-03-01"),
                "?unit=DAY&" + period("2020-01-01", "2021-01-01"),
                "?unit=MONTH&" + period("2010-01-01", "2020-01-01"),
                "?unit=WEEK&" + period("2020-03-01", "2020-03-02") }) {
            send(admin, LOGIN + query).andExpect(status().isBadRequest());
        }
        send(admin, PAGE).andExpect(status().isBadRequest());
        // 윤년 한 해는 통째로 볼 수 있다
        ok(LOGIN + "?unit=DAY&" + period("2020-01-01", "2020-12-31")).andExpect(jsonPath("$.rows", hasSize(366)));
        ok(LOGIN + "?unit=MONTH&" + period("2010-01-01", "2019-12-31")).andExpect(jsonPath("$.rows", hasSize(120)));
    }

    @Test
    void 화면별로_많이_연_차례로_센다() throws Exception {
        pageHist(1, "2020-03-01", "/", "홈", "S");
        pageHist(1, "2020-03-01", "/notice", "옛 공지", "S");
        pageHist(2, "2020-03-01", "/Notice/", "공지사항", "S");
        pageHist(2, "2020-03-02", "/notice", "공지사항", "S");
        pageHist(2, "2020-03-02", "/system/menu", "메뉴관리", "F");
        pageHist(2, "2020-05-01", "/", "홈", "S");

        ok(PAGE + "?" + period("2020-03-01", "2020-03-02"))
                .andExpect(jsonPath("$[*].pageNm", contains("공지사항", "홈", "메뉴관리")))
                .andExpect(jsonPath("$[*].accessCnt", contains(3, 1, 0)))
                .andExpect(jsonPath("$[*].userCnt", contains(2, 1, 0)))
                .andExpect(jsonPath("$[*].denyCnt", contains(0, 0, 1)));
    }

    @Test
    void 엑셀에_같은_숫자가_담기고_업무이력에만_남는다() throws Exception {
        byte[] content = ok(LOGIN + "/excel?unit=DAY&" + period("2020-03-01", "2020-03-03"))
                .andReturn().getResponse().getContentAsByteArray();
        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(content))) {
            Sheet sheet = workbook.getSheetAt(0);
            assertThat(sheet.getLastRowNum()).isEqualTo(3);
            assertThat(sheet.getRow(0).getCell(1).getStringCellValue()).isEqualTo("구간");
            assertThat(sheet.getRow(1).getCell(1).getStringCellValue()).isEqualTo("2020-03-01");
            assertThat(sheet.getRow(1).getCell(2).getNumericCellValue()).isEqualTo(3);
            assertThat(sheet.getRow(1).getCell(4).getNumericCellValue()).isEqualTo(2);
        }
        pageHist(1, "2020-03-01", "/", "홈", "S");
        ok(PAGE + "/excel?" + period("2020-03-01", "2020-03-03"));

        assertThat(jdbcTemplate.queryForList("SELECT page_nm || ' / ' || work_cn FROM cmn_admin_work_hist"
                + " WHERE login_id = 'statadmin' ORDER BY admin_work_hist_id", String.class)).containsExactly(
                        "접속통계 / 기간별 접속통계 다운로드: 2020-03-01 ~ 2020-03-03, 3건",
                        "접속통계 / 화면별 이용통계 다운로드: 2020-03-01 ~ 2020-03-03, 1건");
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM cmn_prvc_access_hist WHERE login_id = 'statadmin'", Integer.class)).isZero();
    }
}
