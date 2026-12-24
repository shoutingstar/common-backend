package com.ldh.backend.cmn.administcode.service.impl;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ldh.backend.cmn.administcode.dto.LegalDong;
import com.ldh.backend.cmn.administcode.service.LegalDongClient;
import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.util.DataGoKrApi;

/**
 * 공공데이터포털 "행정안전부_행정표준코드_법정동코드" 로 법정동 전체를 받아 온다.
 *
 * 2만 건이 넘어 여러 번에 나눠 받는다. 포털 서비스키는 계정마다 하나라
 * 공휴일과 같은 키를 쓰지만, 활용신청은 API 마다 따로 해야 한다.
 */
@Component
public class DataGoKrLegalDongClient implements LegalDongClient {

    private static final Logger LOGGER = LoggerFactory.getLogger(DataGoKrLegalDongClient.class);

    private static final String TARGET = "법정동코드";

    /** 한 번에 받을 건수. */
    static final int NUM_OF_ROWS = 1000;

    /** 응답이 잘못되어 끝없이 부르는 일을 막는다. 10만 건까지 받을 수 있다. */
    private static final int MAX_PAGES = 100;

    /** 시·도의 상위코드 자리에 오는 값. 상위가 없다는 뜻이다. */
    private static final String NO_UPPER = "0000000000";

    private final DataGoKrApi dataGoKrApi;
    private final String baseUrl;
    private final String serviceKey;

    public DataGoKrLegalDongClient(
            ObjectMapper objectMapper,
            @Value("${app.administ-code.base-url:}") String baseUrl,
            @Value("${app.administ-code.service-key:}") String serviceKey) {
        this.dataGoKrApi = new DataGoKrApi(objectMapper, Duration.ofSeconds(30));
        this.baseUrl = baseUrl;
        this.serviceKey = serviceKey;
    }

    @Override
    public boolean isConfigured() {
        return StringUtils.hasText(serviceKey) && StringUtils.hasText(baseUrl);
    }

    @Override
    public List<LegalDong> fetchAll() {
        if (!isConfigured()) {
            throw new BadRequestException(
                    "공공데이터 서비스키가 없습니다. 환경변수 HOLIDAY_SERVICE_KEY 를 넣고 다시 띄우세요.");
        }

        // 받는 사이에 자료가 바뀌면 같은 코드가 두 쪽에 걸쳐 올 수 있다. 코드로 묶어 한 번만 센다.
        Map<String, LegalDong> regions = new LinkedHashMap<>();
        int totalCount = 0;
        for (int pageNo = 1; pageNo <= MAX_PAGES; pageNo++) {
            Page page = parse(fetchPage(pageNo));
            totalCount = page.totalCount();
            page.rows().forEach(region -> regions.put(region.zoneCd(), region));
            if (page.rows().isEmpty() || regions.size() >= totalCount) {
                break;
            }
        }

        // 하나라도 빠지면 받지 못한 코드가 폐지로 처리된다. 맞지 않으면 아무것도 반영하지 않는다.
        if (regions.isEmpty() || regions.size() != totalCount) {
            LOGGER.error("법정동코드를 다 받지 못했다: totalCount={}, fetched={}", totalCount, regions.size());
            throw new BadRequestException("법정동코드를 빠짐없이 받지 못해 반영하지 않았습니다. 잠시 후 다시 시도해 주세요.");
        }
        return List.copyOf(regions.values());
    }

    /** 테스트가 네트워크 대신 준비한 응답을 돌려주려고 덮어쓴다. 그래서 private 이 아니다. */
    String fetchPage(int pageNo) {
        return dataGoKrApi.get(baseUrl, serviceKey,
                "pageNo=" + pageNo + "&numOfRows=" + NUM_OF_ROWS + "&type=json", TARGET);
    }

    /**
     * 응답 한 쪽을 읽는다.
     *
     * StanReginCd 배열 안에 head(전체 건수·결과코드)와 row(자료)가 따로 들어 있다.
     * 자료가 없거나 조건이 틀리면 StanReginCd 없이 RESULT 만 온다.
     */
    private Page parse(String body) {
        JsonNode root = dataGoKrApi.read(body, TARGET);
        checkResult(root.path("RESULT"));

        JsonNode sections = root.path("StanReginCd");
        if (!sections.isArray()) {
            LOGGER.error("법정동코드 응답 모양이 다르다: fields={}", root.properties().stream()
                    .map(Map.Entry::getKey).toList());
            throw new BadRequestException("공공데이터 응답 형식이 예상과 다릅니다.");
        }

        int totalCount = 0;
        List<LegalDong> rows = new ArrayList<>();
        for (JsonNode section : sections) {
            for (JsonNode head : section.path("head")) {
                checkResult(head.path("RESULT"));
                totalCount = Math.max(totalCount, head.path("totalCount").asInt(0));
            }
            for (JsonNode row : section.path("row")) {
                rows.add(toLegalDong(row));
            }
        }
        return new Page(totalCount, rows);
    }

    private void checkResult(JsonNode result) {
        String resultCode = result.path("resultCode").asText("");
        if (!resultCode.isEmpty() && !"INFO-0".equals(resultCode)) {
            String message = result.path("resultMsg").asText("알 수 없는 오류");
            LOGGER.error("공공데이터가 오류를 돌려줬다: target={}, resultCode={}, resultMsg={}",
                    TARGET, resultCode, message);
            throw new BadRequestException("공공데이터 조회에 실패했습니다: " + message);
        }
    }

    private LegalDong toLegalDong(JsonNode row) {
        String zoneCd = row.path("region_cd").asText("").trim();
        String zoneNm = row.path("locatadd_nm").asText("").trim();
        if (!zoneCd.matches("[0-9]{10}") || zoneNm.isEmpty()) {
            // 건너뛰면 그 코드가 폐지로 처리되므로 통째로 멈춘다.
            LOGGER.error("법정동코드 한 건을 읽지 못했다: region_cd={}, locatadd_nm={}", zoneCd, zoneNm);
            throw new BadRequestException("공공데이터 응답 형식이 예상과 다릅니다.");
        }
        String upperZoneCd = row.path("locathigh_cd").asText("").trim();
        return new LegalDong(zoneCd, zoneNm,
                upperZoneCd.matches("[0-9]{10}") && !NO_UPPER.equals(upperZoneCd) ? upperZoneCd : null,
                toDate(row.path("adpt_de").asText("").trim()));
    }

    /** 생성일은 비어 있는 코드가 있다. 읽지 못해도 코드 자체는 쓸 수 있으므로 비워 둔다. */
    private LocalDate toDate(String value) {
        if (value.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(value, DateTimeFormatter.BASIC_ISO_DATE);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private record Page(int totalCount, List<LegalDong> rows) {
    }
}
