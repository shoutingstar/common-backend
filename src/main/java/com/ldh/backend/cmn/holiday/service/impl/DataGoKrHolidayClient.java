package com.ldh.backend.cmn.holiday.service.impl;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.holiday.dto.PublicHoliday;
import com.ldh.backend.cmn.holiday.service.PublicHolidayClient;
import com.ldh.backend.cmn.util.DataGoKrApi;

/**
 * 공공데이터포털 "특일 정보" (한국천문연구원) 로 그 해 법정공휴일을 받아 온다.
 *
 * 서비스키는 소스에 두지 않는다. 환경변수 HOLIDAY_SERVICE_KEY 로 넣는다.
 *   $env:HOLIDAY_SERVICE_KEY = "발급받은서비스키"; .\mvnw.cmd spring-boot:run
 */
@Component
public class DataGoKrHolidayClient implements PublicHolidayClient {

    private static final Logger LOGGER = LoggerFactory.getLogger(DataGoKrHolidayClient.class);

    /** 한 해 공휴일은 많아야 수십 건이라 한 번에 받는다. */
    private static final int NUM_OF_ROWS = 100;

    private final DataGoKrApi dataGoKrApi;
    private final String baseUrl;
    private final String serviceKey;

    public DataGoKrHolidayClient(
            ObjectMapper objectMapper,
            @Value("${app.holiday.base-url:}") String baseUrl,
            @Value("${app.holiday.service-key:}") String serviceKey) {
        this.dataGoKrApi = new DataGoKrApi(objectMapper, Duration.ofSeconds(10));
        this.baseUrl = baseUrl;
        this.serviceKey = serviceKey;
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

        return parse(dataGoKrApi.get(baseUrl, serviceKey,
                "solYear=" + year + "&numOfRows=" + NUM_OF_ROWS + "&_type=json", target(year)), year);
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
        JsonNode root = dataGoKrApi.read(body, target(year));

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

    /** 로그에 적을 이름. */
    private static String target(int year) {
        return "공휴일 " + year;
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
