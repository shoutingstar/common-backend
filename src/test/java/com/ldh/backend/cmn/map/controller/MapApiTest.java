package com.ldh.backend.cmn.map.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import org.assertj.core.data.Offset;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.vo.UserVO;
import com.ldh.backend.cmn.util.CookieUtil;
import com.ldh.backend.cmn.util.JwtProvider;
import com.sun.net.httpserver.HttpServer;

import jakarta.servlet.http.Cookie;

/** 브이월드 대신 이 테스트가 띄운 서버가 답한다. 보내는 요청과 받은 답을 읽는 것까지 실제 HTTP 로 본다. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
@Transactional
class MapApiTest {

    private static final String JSON = "application/json;charset=UTF-8";
    private static final String NOT_FOUND = "{\"response\":{\"status\":\"NOT_FOUND\"}}";

    private record Answer(String type, String body) {
    }

    /** 경로(지번·도로명 검색은 category 까지)마다 돌려줄 답. */
    private static final Map<String, Answer> ANSWERS = new ConcurrentHashMap<>();
    private static final List<Map<String, String>> REQUESTS = new CopyOnWriteArrayList<>();
    private static final HttpServer VWORLD = startServer();

    private static HttpServer startServer() {
        try {
            HttpServer server = HttpServer.create(
                    new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            server.createContext("/", exchange -> {
                Map<String, String> query = UriComponentsBuilder.fromUri(exchange.getRequestURI())
                        .build().getQueryParams().toSingleValueMap();
                query.replaceAll((name, value) ->
                        URLDecoder.decode(value, StandardCharsets.UTF_8));
                REQUESTS.add(query);
                Answer answer = ANSWERS.get(exchange.getRequestURI().getPath()
                        + query.getOrDefault("category", ""));
                byte[] body = answer.body().getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", answer.type());
                exchange.sendResponseHeaders(200, body.length);
                exchange.getResponseBody().write(body);
                exchange.close();
            });
            server.start();
            return server;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @DynamicPropertySource
    static void vworld(DynamicPropertyRegistry registry) {
        registry.add("app.map.base-url", () -> "http://127.0.0.1:" + VWORLD.getAddress().getPort());
        registry.add("app.map.api-key", () -> "TEST-KEY");
        registry.add("app.map.domain", () -> "http://localhost:5173");
    }

    @AfterAll
    static void stopServer() {
        VWORLD.stop(0);
    }

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserDAO userDAO;
    @Autowired
    private JwtProvider jwtProvider;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Cookie cookie;

    @BeforeEach
    void setUp() {
        ANSWERS.clear();
        REQUESTS.clear();
        UserVO vo = new UserVO();
        vo.setLoginId("mapuser");
        vo.setUserNm("지도");
        vo.setPassword("not-used");
        vo.setEmail("mapuser@example.com");
        vo.setEmailVrfcYn("Y");
        vo.setAuthCd("USER");
        userDAO.insert(vo);
        cookie = new Cookie(CookieUtil.ACCESS_TOKEN_COOKIE,
                jwtProvider.createAccessToken(vo.getUserId(), vo.getLoginId()));
    }

    private ResultActions call(String url, Object... vars) throws Exception {
        return mockMvc.perform(get(url, vars).cookie(cookie));
    }

    @Test
    void 로그인해야_쓸_수_있다() throws Exception {
        mockMvc.perform(get("/api/map/config")).andExpect(status().isUnauthorized());
        call("/api/map/config")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.configured").value(true))
                .andExpect(jsonPath("$.apiKey").value("TEST-KEY"))
                .andExpect(jsonPath("$.domain").value("http://localhost:5173"));
    }

    @Test
    void 지적도_칸_번호를_좌표로_바꿔_받아_온다() throws Exception {
        ANSWERS.put("/req/wms", new Answer("image/png", "PNG"));

        call("/api/map/cadastral/6/54/24")
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/png"))
                .andExpect(content().string("PNG"))
                .andExpect(header().string("Cache-Control", containsString("max-age=86400")));

        Map<String, String> sent = REQUESTS.get(0);
        assertThat(sent).containsEntry("key", "TEST-KEY")
                .containsEntry("domain", "http://localhost:5173")
                .containsEntry("styles", "lp_pa_cbnd_bonbun,lp_pa_cbnd_bubun");
        double[] bbox = Arrays.stream(sent.get("bbox").split(","))
                .mapToDouble(Double::parseDouble).toArray();
        // 6단계 한 칸은 약 626km. 54·24 번 칸은 경도 123.75~129.375, 위도 36.6~40.98 이다.
        assertThat(bbox[0]).isCloseTo(13775786.99, Offset.offset(1.0));
        assertThat(bbox[1]).isCloseTo(4383204.95, Offset.offset(1.0));
        assertThat(bbox[2] - bbox[0]).isCloseTo(626172.14, Offset.offset(1.0));
        assertThat(bbox[3] - bbox[1]).isCloseTo(626172.14, Offset.offset(1.0));

        call("/api/map/cadastral/6/54/24?line=true").andExpect(status().isOk());
        assertThat(REQUESTS.get(1)).containsEntry("styles", "lp_pa_cbnd_bonbun_line,lp_pa_cbnd_bubun_line")
                .containsEntry("width", "512").containsEntry("height", "512");
    }

    @Test
    void 범위를_벗어난_칸은_브이월드에_묻지_않는다() throws Exception {
        for (String tile : List.of("5/27/12", "20/1/1", "6/64/24", "6/-1/24")) {
            call("/api/map/cadastral/" + tile).andExpect(status().isBadRequest());
        }
        assertThat(REQUESTS).isEmpty();
    }

    /** 브이월드는 거절할 때도 200 을 준다. 그림이 아니면 사유를 알려 준다. */
    @Test
    void 인증키가_거절되면_사유를_알려_준다() throws Exception {
        ANSWERS.put("/req/wms", new Answer("application/xml;charset=UTF-8",
                "<?xml version=\"1.0\"?><ServiceExceptionReport>"
                        + "<ServiceException code=\"INVALID_KEY\">등록되지 않은 인증키입니다.</ServiceException>"
                        + "</ServiceExceptionReport>"));
        ANSWERS.put("/req/data", new Answer(JSON, "{\"response\":{\"status\":\"ERROR\",\"error\":"
                + "{\"code\":\"INCORRECT_KEY\",\"text\":\"인증키 정보가 올바르지 않습니다.\"}}}"));

        call("/api/map/cadastral/6/54/24").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("브이월드가 요청을 거절했습니다: 등록되지 않은 인증키입니다."));
        call("/api/map/parcel?lon=126.97&lat=37.58").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("브이월드가 요청을 거절했습니다: 인증키 정보가 올바르지 않습니다."));
    }

    @Test
    void 누른_위치의_필지를_준다() throws Exception {
        ANSWERS.put("/req/data", new Answer(JSON, """
                {"response":{"status":"OK","result":{"featureCollection":{"type":"FeatureCollection","features":[
                {"type":"Feature","geometry":{"type":"MultiPolygon","coordinates":[[[[126.97,37.58],[126.98,37.58],[126.98,37.59],[126.97,37.58]]]]},
                "properties":{"pnu":"1111010100100020001","jibun":"2-1대","addr":"서울특별시 종로구 청운동 2-1",
                "gosi_year":"2026","gosi_month":"01","jiga":"4321000"}}]}}}}"""));

        call("/api/map/parcel?lon=126.97&lat=37.58")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pnu").value("1111010100100020001"))
                .andExpect(jsonPath("$.jibun").value("2-1대"))
                .andExpect(jsonPath("$.jiga").value(4321000))
                .andExpect(jsonPath("$.geometry.type").value("MultiPolygon"));
        assertThat(REQUESTS.get(0)).containsEntry("geomFilter", "POINT(126.97 37.58)")
                .containsEntry("data", "LP_PA_CBND_BUBUN");
    }

    @Test
    void 필지가_없는_곳은_404_이고_잘못된_좌표는_400_이다() throws Exception {
        ANSWERS.put("/req/data", new Answer(JSON, NOT_FOUND));
        call("/api/map/parcel?lon=130&lat=37").andExpect(status().isNotFound());
        call("/api/map/parcel?lon=200&lat=37").andExpect(status().isBadRequest());
        call("/api/map/parcel?lon=NaN&lat=37").andExpect(status().isBadRequest());
        assertThat(REQUESTS).hasSize(1);
    }

    @Test
    void 지번과_도로명에서_함께_찾는다() throws Exception {
        ANSWERS.put("/req/searchPARCEL", new Answer(JSON, """
                {"response":{"status":"OK","result":{"items":[{"id":"1","address":{"category":"PARCEL","road":"",
                "parcel":"경기도 성남시 분당구 삼평동 688-1"},"point":{"x":"127.1012","y":"37.4021"}}]}}}"""));
        ANSWERS.put("/req/searchROAD", new Answer(JSON, """
                {"response":{"status":"OK","result":{"items":[{"id":"2","address":{"category":"ROAD",
                "road":"경기도 성남시 분당구 판교로 344","parcel":"삼평동 688-1","bldnm":"엠텍"},"point":{"x":"127.1","y":"37.4"}}]}}}"""));

        call("/api/map/addresses?keyword={k}", "판교 & 삼평동")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].roadAddr").doesNotExist())
                .andExpect(jsonPath("$[0].lon").value(127.1012))
                .andExpect(jsonPath("$[1].bldNm").value("엠텍"));
        // 검색어의 & 가 다른 조건으로 새지 않는다.
        assertThat(REQUESTS).allSatisfy(sent -> assertThat(sent).containsEntry("query", "판교 & 삼평동"));

        ANSWERS.put("/req/searchPARCEL", new Answer(JSON, NOT_FOUND));
        ANSWERS.put("/req/searchROAD", new Answer(JSON, NOT_FOUND));
        call("/api/map/addresses?keyword=x").andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
        call("/api/map/addresses?keyword= ").andExpect(status().isBadRequest());
    }

    @Test
    void 지도_메뉴는_모든_권한이_본다() {
        assertThat(jdbcTemplate.queryForList("""
                SELECT a.auth_cd FROM cmn_menu m
                  JOIN cmn_program p ON p.program_id = m.program_id
                  JOIN cmn_menu_authority a ON a.menu_id = m.menu_id
                 WHERE p.program_url = '/map' ORDER BY a.auth_cd""", String.class))
                .containsExactly("ADMIN", "USER");
    }
}
