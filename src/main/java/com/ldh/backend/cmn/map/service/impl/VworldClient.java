package com.ldh.backend.cmn.map.service.impl;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ldh.backend.cmn.exception.BadRequestException;

/**
 * 브이월드(국토교통부 공간정보 오픈플랫폼) 호출.
 *
 * 인증키는 소스에 두지 않는다. 환경변수 VWORLD_API_KEY 나 config/application.yml 로 넣는다.
 * 주소에 인증키가 들어 있으므로 주소도 로그에 남기지 않는다.
 */
@Component
public class VworldClient {

    private static final Logger LOGGER = LoggerFactory.getLogger(VworldClient.class);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String baseUrl;
    private final String apiKey;
    private final String domain;

    public VworldClient(ObjectMapper objectMapper,
            @Value("${app.map.base-url:}") String baseUrl,
            @Value("${app.map.api-key:}") String apiKey,
            @Value("${app.map.domain:}") String domain) {
        this.objectMapper = objectMapper;
        this.baseUrl = baseUrl;
        this.apiKey = apiKey.strip();
        this.domain = domain.strip();

        // 브이월드가 느릴 때 요청이 매달려 있지 않도록 시간 제한을 둔다.
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(10));
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    boolean isConfigured() {
        return StringUtils.hasText(apiKey);
    }

    String getBaseUrl() {
        return baseUrl;
    }

    String getApiKey() {
        return apiKey;
    }

    String getDomain() {
        return domain;
    }

    /**
     * 데이터·검색 API 를 부르고 response 안쪽을 돌려준다.
     * 찾은 것이 없으면(NOT_FOUND) result 가 없는 응답이 그대로 온다.
     */
    JsonNode getJson(String path, Map<String, String> params) {
        byte[] body = call(path, params).getBody();
        JsonNode response;
        try {
            response = objectMapper.readTree(body == null ? new byte[0] : body).path("response");
        } catch (IOException e) {
            throw unreadable(path);
        }

        String status = response.path("status").asText("");
        if ("ERROR".equals(status)) {
            throw rejected(path, response.path("error").path("text").asText("알 수 없는 오류"));
        }
        if (status.isEmpty()) {
            throw unreadable(path);
        }
        return response;
    }

    /** 그림을 받는다. 브이월드는 거절할 때도 200 을 주고 본문에 XML 로 사유를 적어 보낸다. */
    byte[] getImage(String path, Map<String, String> params) {
        ResponseEntity<byte[]> response = call(path, params);
        MediaType type = response.getHeaders().getContentType();
        byte[] body = response.getBody();
        if (body == null || type == null || !"image".equals(type.getType())) {
            String text = body == null ? "" : new String(body, StandardCharsets.UTF_8);
            throw rejected(path, text.replaceAll("(?s)<[^>]*>", " ").strip());
        }
        return body;
    }

    private ResponseEntity<byte[]> call(String path, Map<String, String> params) {
        if (!isConfigured()) {
            throw new BadRequestException("브이월드 인증키가 없습니다. 관리자에게 문의하세요.");
        }

        Map<String, String> all = new LinkedHashMap<>(params);
        all.put("key", apiKey);
        all.put("domain", domain);
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(baseUrl + path);
        all.keySet().forEach(name -> builder.queryParam(name, "{" + name + "}"));
        URI uri = builder.encode().buildAndExpand(all).toUri();

        try {
            return restClient.get().uri(uri).retrieve()
                    .onStatus(HttpStatusCode::isError, (request, response) -> { })
                    .toEntity(byte[].class);
        } catch (RestClientException e) {
            // 예외 메시지에 주소가 들어 있을 수 있어 종류만 남긴다.
            LOGGER.error("브이월드 호출 실패: path={}, cause={}", path,
                    e.getMostSpecificCause().getClass().getSimpleName());
            throw new BadRequestException("브이월드에 연결하지 못했습니다. 잠시 후 다시 시도해 주세요.");
        }
    }

    private static BadRequestException rejected(String path, String reason) {
        // 사유가 길면(오류 페이지가 통째로 온 경우 등) 앞부분만 쓴다.
        String brief = reason.isBlank() ? "알 수 없는 오류"
                : reason.substring(0, Math.min(reason.length(), 100));
        LOGGER.error("브이월드가 요청을 거절했다: path={}, reason={}", path, brief);
        return new BadRequestException("브이월드가 요청을 거절했습니다: " + brief);
    }

    private static BadRequestException unreadable(String path) {
        LOGGER.error("브이월드 응답을 읽지 못했다: path={}", path);
        return new BadRequestException("브이월드 응답을 읽지 못했습니다. 잠시 후 다시 시도해 주세요.");
    }
}
