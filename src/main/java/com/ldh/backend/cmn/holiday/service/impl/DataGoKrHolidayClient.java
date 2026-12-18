package com.ldh.backend.cmn.holiday.service.impl;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.holiday.dto.PublicHoliday;
import com.ldh.backend.cmn.holiday.service.PublicHolidayClient;

/**
 * 공공데이터포털 "특일 정보" (한국천문연구원) 로 그 해 법정공휴일을 받아 온다.
 *
 * 서비스키는 소스에 두지 않는다. 환경변수 HOLIDAY_SERVICE_KEY 로 넣는다.
 *   $env:HOLIDAY_SERVICE_KEY = "발급받은서비스키"; .\mvnw.cmd spring-boot:run
 *
 * 포털은 서비스키를 "인코딩"과 "디코딩" 두 가지로 보여 준다. 어느 쪽을 넣어도 되게
 * % 가 들어 있으면 이미 인코딩된 것으로 보고 그대로 쓰고, 아니면 여기서 인코딩한다.
 */
@Component
public class DataGoKrHolidayClient implements PublicHolidayClient {

    private static final Logger LOGGER = LoggerFactory.getLogger(DataGoKrHolidayClient.class);

    /** 한 해 공휴일은 많아야 수십 건이라 한 번에 받는다. */
    private static final int NUM_OF_ROWS = 100;

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String baseUrl;
    private final String serviceKey;

    public DataGoKrHolidayClient(
            ObjectMapper objectMapper,
            @Value("${app.holiday.base-url:}") String baseUrl,
            @Value("${app.holiday.service-key:}") String serviceKey) {
        this.objectMapper = objectMapper;
        this.baseUrl = baseUrl;
        this.serviceKey = serviceKey;

        // 외부 API 가 느릴 때 요청이 매달려 있지 않도록 시간 제한을 둔다.
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(10));
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    @Override
    public boolean isConfigured() {
        return StringUtils.hasText(serviceKey) && StringUtils.hasText(baseUrl);
    }

    @Override
    public List<PublicHoliday> fetch(int year) {
        if (!isConfigured()) {
            throw new BadRequestException(
                    "공공데이터 서비스키가 없습니다. 환경변수 HOLIDAY_SERVICE_KEY 를 넣고 다시 띄우세요.");
        }

        String body;
        try {
            body = restClient.get().uri(buildUri(year)).retrieve()
                    // 4xx/5xx 에서도 본문을 받는다. 서비스키가 왜 거절됐는지는 본문에만 적혀 온다.
                    .onStatus(HttpStatusCode::isError, (request, response) -> { })
                    .body(String.class);
        } catch (RestClientException e) {
            // 서비스키는 로그에 남기지 않는다. 주소에 들어 있으므로 주소도 남기지 않는다.
            LOGGER.error("공공데이터 공휴일 조회 실패: year={}", year, e);
            throw new BadRequestException("공공데이터에서 공휴일을 가져오지 못했습니다. 잠시 후 다시 시도해 주세요.");
        }
        return parse(body, year);
    }

    /**
     * 서비스키가 들어간 주소는 직접 조립한다.
     * UriComponentsBuilder 에 맡기면 이미 인코딩된 키의 % 를 %25 로 한 번 더 인코딩해 버린다.
     */
    private URI buildUri(int year) {
        String key = serviceKey.contains("%")
                ? serviceKey
                : URLEncoder.encode(serviceKey, StandardCharsets.UTF_8);
        return URI.create(baseUrl
                + "?serviceKey=" + key
                + "&solYear=" + year
                + "&numOfRows=" + NUM_OF_ROWS
                + "&_type=json");
    }

    /**
     * 응답을 공휴일 목록으로 바꾼다.
     *
     * 이 API 는 건수에 따라 모양이 달라진다. 0 건이면 items 가 빈 문자열,
     * 1 건이면 item 이 객체, 여러 건이면 item 이 배열이다. 셋 다 받아 준다.
     *
     * 세 모양을 모두 확인해야 해서 테스트가 직접 부른다. 그래서 private 이 아니다.
     */
    List<PublicHoliday> parse(String body, int year) {
        if (!StringUtils.hasText(body)) {
            throw new BadRequestException("공공데이터 응답이 비어 있습니다.");
        }
        JsonNode root;
        try {
            root = objectMapper.readTree(body);
        } catch (com.fasterxml.jackson.core.JacksonException e) {
            // 서비스키가 틀리면 JSON 대신 XML 오류문서가 온다.
            LOGGER.error("공공데이터 응답을 읽지 못했다: year={}", year, e);
            throw new BadRequestException(
                    "공공데이터 응답을 읽지 못했습니다. 서비스키가 올바른지 확인해 주세요.");
        }

        // 서비스키가 거절되면 평소와 다른 모양(OpenAPI_ServiceResponse)으로 사유가 온다.
        JsonNode errorHeader = root.path("OpenAPI_ServiceResponse").path("cmmMsgHeader");
        if (!errorHeader.isMissingNode()) {
            String reason = errorHeader.path("returnAuthMsg").asText(
                    errorHeader.path("errMsg").asText("알 수 없는 오류"));
            LOGGER.error("공공데이터가 요청을 거절했다: year={}, reason={}", year, reason);
            throw new BadRequestException(
                    "공공데이터가 요청을 거절했습니다: " + reason + ". 서비스키를 확인해 주세요.");
        }

        JsonNode header = root.path("response").path("header");
        String resultCode = header.path("resultCode").asText("");
        if (!resultCode.isEmpty() && !"00".equals(resultCode)) {
            String message = header.path("resultMsg").asText("알 수 없는 오류");
            LOGGER.error("공공데이터가 오류를 돌려줬다: year={}, resultCode={}, resultMsg={}",
                    year, resultCode, message);
            throw new BadRequestException("공공데이터 조회에 실패했습니다: " + message);
        }

        JsonNode item = root.path("response").path("body").path("items").path("item");
        List<PublicHoliday> holidays = new ArrayList<>();
        if (item.isArray()) {
            for (JsonNode node : item) {
                addIfHoliday(holidays, node);
            }
        } else if (item.isObject()) {
            addIfHoliday(holidays, item);
        }
        return holidays;
    }

    /** 특일 정보에는 기념일·절기도 섞여 오므로 실제로 쉬는 날만 고른다. */
    private void addIfHoliday(List<PublicHoliday> holidays, JsonNode node) {
        if (!"Y".equalsIgnoreCase(node.path("isHoliday").asText(""))) {
            return;
        }
        String locdate = node.path("locdate").asText("");
        String dateName = node.path("dateName").asText("");
        if (locdate.length() != 8 || dateName.isBlank()) {
            return;
        }
        try {
            holidays.add(new PublicHoliday(
                    LocalDate.parse(locdate, DateTimeFormatter.BASIC_ISO_DATE),
                    dateName.trim()));
        } catch (java.time.format.DateTimeParseException e) {
            LOGGER.warn("공휴일 날짜를 읽지 못해 건너뛴다: locdate={}", locdate);
        }
    }
}
