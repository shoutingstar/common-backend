package com.ldh.backend.cmn.bbs.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.vo.UserVO;
import com.ldh.backend.cmn.util.CookieUtil;
import com.ldh.backend.cmn.util.JwtProvider;

import jakarta.servlet.http.Cookie;

/** 공지사항과 자유게시판의 권한, 목록, 첨부파일을 실제 요청으로 확인한다. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
@TestPropertySource(properties = "app.upload.root=${java.io.tmpdir}/ldh-bbs-test")
@Transactional
class BbsApiTest {

    private static final String NOTICE = "/api/notices";
    private static final String BOARD = "/api/boards";
    private static final byte[] PDF = "%PDF-1.7 내용".getBytes(StandardCharsets.UTF_8);
    private static final byte[] ZIP = { 'P', 'K', 3, 4, 9 };
    private static final byte[] OLE = { (byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0,
            (byte) 0xA1, (byte) 0xB1, 0x1A, (byte) 0xE1, 5 };
    private static final byte[] PNG = { (byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 1 };
    private static final byte[] EXE = { 'M', 'Z', 0, 0 };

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
        admin = login("bbsadmin", "ADMIN");
        writer = login("bbswriter", "USER");
        other = login("bbsother", "USER");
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

    private static MockMultipartFile file(String name, byte[] bytes) {
        return new MockMultipartFile("files", name, "text/html", bytes);
    }

    private ResultActions send(Cookie who, HttpMethod method, String path, Map<String, Object> bbs,
            MockMultipartFile... files) throws Exception {
        var request = multipart(method, path).file(new MockMultipartFile("bbs", "",
                MediaType.APPLICATION_JSON_VALUE, objectMapper.writeValueAsBytes(bbs)));
        for (MockMultipartFile file : files) {
            request.file(file);
        }
        return mockMvc.perform(request.cookie(who));
    }

    private static Map<String, Object> bbs(String title) {
        return Map.of("bbsSj", title, "bbsCn", "내용 " + title);
    }

    private static Map<String, Object> fixed(String title) {
        return Map.of("bbsSj", title, "bbsCn", "내용 " + title, "topFix", true);
    }

    private long create(Cookie who, String path, Map<String, Object> bbs, MockMultipartFile... files)
            throws Exception {
        return ((Number) JsonPath.read(body(send(who, HttpMethod.POST, path, bbs, files)
                .andExpect(status().isCreated())), "$.bbsId")).longValue();
    }

    private static String body(ResultActions result) throws Exception {
        return result.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    private List<Long> fileIds(long bbsId) {
        return jdbcTemplate.queryForList("SELECT file_id FROM cmn_bbs_file WHERE bbs_id = ? ORDER BY 1",
                Long.class, bbsId);
    }

    private List<Path> filePaths(long bbsId) {
        return jdbcTemplate.queryForList("SELECT file_path FROM cmn_bbs_file WHERE bbs_id = ? ORDER BY file_id",
                String.class, bbsId).stream().map(Path.of(uploadRoot)::resolve).toList();
    }

    @Test
    void 공지사항은_관리자만_쓰고_모두가_읽는다() throws Exception {
        long id = create(admin, NOTICE, bbs("점검 안내"));

        send(writer, HttpMethod.POST, NOTICE, bbs("가짜 공지")).andExpect(status().isForbidden());
        send(writer, HttpMethod.PUT, NOTICE + "/" + id, bbs("바꿈")).andExpect(status().isForbidden());
        mockMvc.perform(delete(NOTICE + "/{id}", id).cookie(writer)).andExpect(status().isForbidden());

        mockMvc.perform(get(NOTICE + "/{id}", id).cookie(writer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bbsCn").value("내용 점검 안내"))
                .andExpect(jsonPath("$.editable").value(false))
                .andExpect(jsonPath("$.deletable").value(false));
        // 다른 관리자가 쓴 공지도 고치고 지운다
        Cookie admin2 = login("bbsadmin2", "ADMIN");
        send(admin2, HttpMethod.PUT, NOTICE + "/" + id, bbs("점검 연기")).andExpect(status().isOk())
                .andExpect(jsonPath("$.bbsSj").value("점검 연기"))
                .andExpect(jsonPath("$.userNm").value("이름-bbsadmin"));
        mockMvc.perform(delete(NOTICE + "/{id}", id).cookie(admin2)).andExpect(status().isNoContent());
        mockMvc.perform(get(NOTICE + "/{id}", id).cookie(writer)).andExpect(status().isNotFound());
    }

    @Test
    void 자유게시판은_쓴_사람만_고치고_관리자는_지우기만_한다() throws Exception {
        long id = create(writer, BOARD, bbs("점심 추천"));

        mockMvc.perform(get(BOARD + "/{id}", id).cookie(writer))
                .andExpect(jsonPath("$.editable").value(true)).andExpect(jsonPath("$.deletable").value(true));
        mockMvc.perform(get(BOARD + "/{id}", id).cookie(other))
                .andExpect(jsonPath("$.editable").value(false)).andExpect(jsonPath("$.deletable").value(false))
                // 아이디는 다른 사용자에게 주지 않는다
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("\"loginId\""))));
        mockMvc.perform(get(BOARD + "/{id}", id).cookie(admin))
                .andExpect(jsonPath("$.editable").value(false)).andExpect(jsonPath("$.deletable").value(true));

        send(other, HttpMethod.PUT, BOARD + "/" + id, bbs("바꿈")).andExpect(status().isForbidden());
        send(admin, HttpMethod.PUT, BOARD + "/" + id, bbs("바꿈")).andExpect(status().isForbidden());
        mockMvc.perform(delete(BOARD + "/{id}", id).cookie(other)).andExpect(status().isForbidden());
        send(writer, HttpMethod.PUT, BOARD + "/" + id, bbs("저녁 추천")).andExpect(status().isOk());
        mockMvc.perform(delete(BOARD + "/{id}", id).cookie(admin)).andExpect(status().isNoContent());
        mockMvc.perform(get(BOARD)).andExpect(status().isUnauthorized());
    }

    /** 공지 번호를 자유게시판 경로로 부르면 권한 규칙이 바뀌므로 없는 글로 본다. */
    @Test
    void 다른_게시판의_글은_없는_글이다() throws Exception {
        long notice = create(admin, NOTICE, bbs("공지"), file("a.pdf", PDF));
        long post = create(writer, BOARD, bbs("글"));

        mockMvc.perform(get(BOARD + "/{id}", notice).cookie(admin)).andExpect(status().isNotFound());
        mockMvc.perform(delete(BOARD + "/{id}", notice).cookie(admin)).andExpect(status().isNotFound());
        mockMvc.perform(get(BOARD + "/{id}/files/{f}", notice, fileIds(notice).get(0)).cookie(admin))
                .andExpect(status().isNotFound());
        send(admin, HttpMethod.PUT, NOTICE + "/" + post, bbs("바꿈")).andExpect(status().isNotFound());
        mockMvc.perform(get(NOTICE).cookie(writer)).andExpect(jsonPath("$.content[*].bbsSj", contains("공지")));
    }

    @Test
    void 고정한_공지가_먼저_오고_검색과_쪽_넘김이_된다() throws Exception {
        create(admin, NOTICE, fixed("고정_공지"));
        create(admin, NOTICE, bbs("둘째 공지"));
        create(admin, NOTICE, bbs("셋째 공지"), file("a.pdf", PDF));

        mockMvc.perform(get(NOTICE).cookie(writer))
                .andExpect(jsonPath("$.content[*].bbsSj", contains("고정_공지", "셋째 공지", "둘째 공지")))
                .andExpect(jsonPath("$.content[0].topFix").value(true))
                .andExpect(jsonPath("$.content[1].fileCnt").value(1))
                .andExpect(jsonPath("$.content[0].bbsCn").doesNotExist());
        // _ 는 아무 글자가 아니라 글자 그대로 찾는다
        mockMvc.perform(get(NOTICE).param("keyword", "_공지").cookie(writer))
                .andExpect(jsonPath("$.content[*].bbsSj", contains("고정_공지")));
        mockMvc.perform(get(NOTICE).param("keyword", "내용 둘째").cookie(writer))
                .andExpect(jsonPath("$.content[*].bbsSj", contains("둘째 공지")));
        mockMvc.perform(get(NOTICE).param("keyword", "bbsadmin").cookie(writer))
                .andExpect(jsonPath("$.totalCount").value(3));
        mockMvc.perform(get(NOTICE).param("size", "2").param("page", "2").cookie(writer))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content[*].bbsSj", contains("둘째 공지")));
    }

    /** 오늘에서 from 일, to 일만큼 떨어진 기간에 팝업으로 띄울 공지. */
    private static Map<String, Object> popup(String title, String ntcTyCd, int from, int to) {
        LocalDate today = LocalDate.now();
        Map<String, Object> notice = new HashMap<>(bbs(title));
        notice.putAll(Map.of("ntcTyCd", ntcTyCd, "popup", true,
                "popupBgngDe", today.plusDays(from).toString(), "popupEndDe", today.plusDays(to).toString()));
        return notice;
    }

    @Test
    void 팝업은_기간_안에만_뜨고_긴급이_먼저다() throws Exception {
        create(admin, NOTICE, popup("긴급 점검", "02", 0, 0));
        create(admin, NOTICE, popup("오늘 끝", "01", -3, 0), file("a.pdf", PDF));
        long id = create(admin, NOTICE, popup("오늘 시작", "01", 0, 3));
        create(admin, NOTICE, popup("어제 끝", "02", -3, -1));
        create(admin, NOTICE, popup("내일 시작", "02", 1, 3));
        create(admin, NOTICE, bbs("팝업 아님"));

        mockMvc.perform(get(NOTICE + "/popups").cookie(writer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].bbsSj", contains("긴급 점검", "오늘 시작", "오늘 끝")))
                .andExpect(jsonPath("$[0].ntcTyNm").value("긴급"))
                .andExpect(jsonPath("$[0].bbsCn").value("내용 긴급 점검"))
                .andExpect(jsonPath("$[2].fileCnt").value(1));
        mockMvc.perform(get(NOTICE + "/popups")).andExpect(status().isUnauthorized());

        // 팝업을 끄면 기간도 지운다
        send(admin, HttpMethod.PUT, NOTICE + "/" + id, bbs("오늘 시작")).andExpect(status().isOk())
                .andExpect(jsonPath("$.popup").value(false))
                .andExpect(jsonPath("$.popupBgngDe").isEmpty());
        mockMvc.perform(get(NOTICE + "/popups").cookie(writer))
                .andExpect(jsonPath("$[*].bbsSj", contains("긴급 점검", "오늘 끝")));
    }

    @Test
    void 팝업_기간과_공지유형이_잘못되면_거절한다() throws Exception {
        send(admin, HttpMethod.POST, NOTICE, popup("거꾸로", "01", 1, 0)).andExpect(status().isBadRequest());
        send(admin, HttpMethod.POST, NOTICE, popup("없는 유형", "03", 0, 1)).andExpect(status().isBadRequest());
        Map<String, Object> noEnd = popup("끝이 없음", "01", 0, 1);
        noEnd.remove("popupEndDe");
        send(admin, HttpMethod.POST, NOTICE, noEnd).andExpect(status().isBadRequest());
    }

    @Test
    void 공지를_유형으로_가려_본다() throws Exception {
        create(admin, NOTICE, bbs("일반 공지"));
        create(admin, NOTICE, popup("긴급 공지", "02", 0, 0));

        mockMvc.perform(get(NOTICE).cookie(writer)).andExpect(jsonPath("$.totalCount").value(2))
                .andExpect(jsonPath("$.content[*].ntcTyNm", contains("긴급", "일반")));
        mockMvc.perform(get(NOTICE).param("ntcTyCd", "02").cookie(writer))
                .andExpect(jsonPath("$.totalCount").value(1))
                .andExpect(jsonPath("$.content[*].bbsSj", contains("긴급 공지")));
    }

    @Test
    void 자유게시판_글은_팝업이나_긴급이_될_수_없다() throws Exception {
        send(admin, HttpMethod.POST, BOARD, popup("글", "02", 0, 0)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.ntcTyCd").value("01"))
                .andExpect(jsonPath("$.popup").value(false));
        mockMvc.perform(get(NOTICE + "/popups").cookie(writer)).andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void 자유게시판_글은_고정할_수_없고_작성자를_꾸밀_수_없다() throws Exception {
        send(writer, HttpMethod.POST, BOARD,
                Map.of("bbsSj", "제목", "bbsCn", "내용", "topFix", true, "userId", 1, "inqireCo", 999, "bbsSeCd", "01"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.topFix").value(false))
                .andExpect(jsonPath("$.inqireCo").value(0))
                .andExpect(jsonPath("$.userNm").value("이름-bbswriter"));
    }

    @Test
    void 글을_열_때만_조회수가_오른다() throws Exception {
        long id = create(writer, BOARD, bbs("글"));
        mockMvc.perform(get(BOARD + "/{id}", id).cookie(other)).andExpect(jsonPath("$.inqireCo").value(1));
        mockMvc.perform(get(BOARD).cookie(other)).andExpect(jsonPath("$.content[0].inqireCo").value(1));
        send(writer, HttpMethod.PUT, BOARD + "/" + id, bbs("고침")).andExpect(jsonPath("$.inqireCo").value(1));
        mockMvc.perform(get(BOARD + "/{id}", id).cookie(other)).andExpect(jsonPath("$.inqireCo").value(2));
    }

    @Test
    void 문서와_그림을_받아_늘_내려받기로_준다() throws Exception {
        long id = create(writer, BOARD, bbs("첨부"), file("보고서 1.pdf", PDF), file("표.XLSX", ZIP),
                file("계획.hwp", OLE), file("압축.zip", ZIP), file("사진.png", PNG));

        String response = mockMvc.perform(get(BOARD + "/{id}/files/{f}", id, fileIds(id).get(0)).cookie(other))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_OCTET_STREAM))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("Content-Disposition", startsWith("attachment;")))
                .andExpect(content().bytes(PDF))
                .andReturn().getResponse().getHeader("Content-Disposition");
        assertThat(URLDecoder.decode(response, StandardCharsets.UTF_8)).contains("보고서 1.pdf");

        mockMvc.perform(get(BOARD + "/{id}", id).cookie(other))
                .andExpect(jsonPath("$.files.length()").value(5))
                .andExpect(jsonPath("$.files[1].fileNm").value("표.XLSX"))
                .andExpect(jsonPath("$.files[0].filePath").doesNotExist());
        mockMvc.perform(get(BOARD + "/{id}/files/{f}", id, fileIds(id).get(0))).andExpect(status().isUnauthorized());
        long another = create(writer, BOARD, bbs("다른 글"));
        mockMvc.perform(get(BOARD + "/{id}/files/{f}", another, fileIds(id).get(0)).cookie(other))
                .andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(strings = { "run.exe", "page.html", "그림.svg", "script.js", "이름없음", "문서.pdf", "사진.png", "표.xlsx" })
    void 받지_않는_형식과_이름만_바꾼_파일을_거절한다(String name) throws Exception {
        send(writer, HttpMethod.POST, BOARD, bbs("파일"), file(name, EXE)).andExpect(status().isBadRequest());
    }

    @Test
    void 크기와_개수를_넘기면_거절한다() throws Exception {
        byte[] tooBig = Arrays.copyOf(PDF, 10 * 1024 * 1024 + 1);
        send(writer, HttpMethod.POST, BOARD, bbs("큰 파일"), file("a.pdf", tooBig)).andExpect(status().isBadRequest());
        send(writer, HttpMethod.POST, BOARD, bbs("빈 파일"), file("a.pdf", new byte[0]))
                .andExpect(status().isBadRequest());

        MockMultipartFile[] five = new MockMultipartFile[5];
        Arrays.fill(five, file("a.pdf", PDF));
        long id = create(writer, BOARD, bbs("다섯"), five);
        send(writer, HttpMethod.PUT, BOARD + "/" + id, bbs("여섯"), file("b.pdf", PDF))
                .andExpect(status().isBadRequest());
        // 하나를 떼면 하나를 더할 수 있다
        send(writer, HttpMethod.PUT, BOARD + "/" + id,
                Map.of("bbsSj", "교체", "bbsCn", "내용", "removeFileIds", List.of(fileIds(id).get(0))),
                file("b.pdf", PDF))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.files.length()").value(5))
                .andExpect(jsonPath("$.files[4].fileNm").value("b.pdf"));
    }

    @Test
    void 파일_이름에서_경로와_보이지_않는_글자를_지운다() throws Exception {
        long id = create(writer, BOARD, bbs("이름"), file("../../etc\\보고\u202Efdp\r\n.pdf", PDF));

        mockMvc.perform(get(BOARD + "/{id}", id).cookie(writer))
                .andExpect(jsonPath("$.files[0].fileNm").value("보고fdp.pdf"));
        assertThat(filePaths(id).get(0).normalize()).startsWith(Path.of(uploadRoot).resolve("bbs").normalize());
    }

    @Test
    void 남의_글의_첨부파일_번호를_넣어도_지워지지_않는다() throws Exception {
        long victim = create(other, BOARD, bbs("남의 글"), file("a.pdf", PDF));
        long mine = create(writer, BOARD, bbs("내 글"));

        send(writer, HttpMethod.PUT, BOARD + "/" + mine,
                Map.of("bbsSj", "내 글", "bbsCn", "내용", "removeFileIds", fileIds(victim)))
                .andExpect(status().isOk());
        assertThat(fileIds(victim)).hasSize(1);
    }

    @Test
    void 제목과_내용이_없으면_거절한다() throws Exception {
        send(writer, HttpMethod.POST, BOARD, Map.of("bbsSj", " ", "bbsCn", "내용")).andExpect(status().isBadRequest());
        send(writer, HttpMethod.POST, BOARD, Map.of("bbsSj", "제목", "bbsCn", "")).andExpect(status().isBadRequest());
        send(writer, HttpMethod.POST, BOARD, Map.of("bbsSj", "제목", "bbsCn", "가".repeat(10001)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void 등록과_내려받기가_업무이력에_남는다() throws Exception {
        long id = create(admin, NOTICE, bbs("공지"), file("안내.pdf", PDF));
        mockMvc.perform(get(NOTICE + "/{id}/files/{f}", id, fileIds(id).get(0)).cookie(writer))
                .andExpect(status().isOk());

        assertThat(jdbcTemplate.queryForList(
                "SELECT work_cn FROM cmn_user_work_hist WHERE login_id IN ('bbsadmin', 'bbswriter') ORDER BY 1",
                String.class))
                .containsExactlyInAnyOrder("공지사항 등록: 공지", "공지사항 첨부파일 다운로드: 공지 - 안내.pdf");
    }

    /** 파일은 DB 가 확정된 뒤에 지워야 한다. 그래서 여기서만 실제로 확정하고 끝에 직접 지운다. */
    @Test
    void 파일을_떼거나_글을_지우면_저장된_파일도_지우고_실패하면_남기지_않는다() throws Exception {
        long id = create(writer, BOARD, bbs("첨부"), file("a.pdf", PDF), file("b.pdf", PDF));
        try {
            List<Path> paths = filePaths(id);
            commit();
            assertThat(paths).allSatisfy(path -> assertThat(path).exists());

            send(writer, HttpMethod.PUT, BOARD + "/" + id,
                    Map.of("bbsSj", "뗌", "bbsCn", "내용", "removeFileIds", List.of(fileIds(id).get(0))))
                    .andExpect(status().isOk());
            assertThat(paths.get(0)).exists();
            commit();
            assertThat(paths.get(0)).doesNotExist();
            assertThat(paths.get(1)).exists();

            // 둘째 파일이 거절되면 먼저 저장한 첫째 파일도 남지 않는다
            Path dir = Path.of(uploadRoot).resolve("bbs");
            int before = dir.toFile().list().length;
            send(writer, HttpMethod.PUT, BOARD + "/" + id, bbs("실패"), file("c.pdf", PDF), file("d.exe", EXE))
                    .andExpect(status().isBadRequest());
            TestTransaction.end();
            TestTransaction.start();
            assertThat(dir.toFile().list()).hasSize(before);
            assertThat(fileIds(id)).hasSize(1);

            mockMvc.perform(delete(BOARD + "/{id}", id).cookie(writer)).andExpect(status().isNoContent());
            commit();
            assertThat(paths.get(1)).doesNotExist();
        } finally {
            jdbcTemplate.update("DELETE FROM cmn_bbs_file WHERE bbs_id = ?", id);
            jdbcTemplate.update("DELETE FROM cmn_bbs WHERE bbs_id = ?", id);
            jdbcTemplate.update("DELETE FROM cmn_user_work_hist WHERE login_id = 'bbswriter'");
            jdbcTemplate.update("DELETE FROM cmn_user WHERE login_id IN ('bbsadmin', 'bbswriter', 'bbsother')");
            commit();
        }
    }

    private static void commit() {
        TestTransaction.flagForCommit();
        TestTransaction.end();
        TestTransaction.start();
    }
}
