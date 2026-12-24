package com.ldh.backend.cmn.util;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ldh.backend.cmn.exception.BadRequestException;

/**
 * 공공데이터포털(apis.data.go.kr) 호출에서 모든 API 가 똑같은 부분.
 *
 * 서비스키 인코딩, 시간 제한, 포털이 요청을 거절했을 때의 처리를 맡는다.
 * 응답 본문의 모양은 API 마다 달라 각 클라이언트가 읽는다.
 *
 * 서비스키는 로그에 남기지 않는다. 주소에 들어 있으므로 주소도 남기지 않는다.
 */
public class DataGoKrApi {

    private static final Logger LOGGER = LoggerFactory.getLogger(DataGoKrApi.class);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public DataGoKrApi(ObjectMapper objectMapper, Duration readTimeout) {
        this.objectMapper = objectMapper;

        // 외부 API 가 느릴 때 요청이 매달려 있지 않도록 시간 제한을 둔다.
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(readTimeout);
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    /**
     * 부르고 본문을 돌려준다.
     *
     * 주소는 직접 조립한다. UriComponentsBuilder 에 맡기면
     * 이미 인코딩된 서비스키의 % 를 %25 로 한 번 더 인코딩해 버린다.
     *
     * @param query  서비스키를 뺀 나머지 조건 (예: {@code pageNo=1&type=json})
     * @param target 로그에 적을 이름. 무엇을 받다가 실패했는지
     */
    public String get(String baseUrl, String serviceKey, String query, String target) {
        URI uri = URI.create(baseUrl + "?serviceKey=" + encodeKey(serviceKey) + "&" + query);
        try {
            return restClient.get().uri(uri).retrieve()
                    // 4xx/5xx 에서도 본문을 받는다. 서비스키가 왜 거절됐는지는 본문에만 적혀 온다.
                    .onStatus(HttpStatusCode::isError, (request, response) -> { })
                    .body(String.class);
        } catch (RestClientException e) {
            // 예외 메시지에 주소가 들어 있을 수 있어 종류만 남긴다.
            LOGGER.error("공공데이터 조회 실패: target={}, cause={}", target,
                    e.getMostSpecificCause().getClass().getSimpleName());
            throw new BadRequestException("공공데이터에서 가져오지 못했습니다. 잠시 후 다시 시도해 주세요.");
        }
    }

    /** 본문을 JSON 으로 읽는다. 포털이 요청을 거절한 응답이면 사유를 담아 예외를 던진다. */
    public JsonNode read(String body, String target) {
        if (!StringUtils.hasText(body)) {
            throw new BadRequestException("공공데이터 응답이 비어 있습니다.");
        }
        JsonNode root;
        try {
            root = objectMapper.readTree(body);
        } catch (com.fasterxml.jackson.core.JacksonException e) {
            // 서비스키가 틀리면 JSON 대신 XML 오류문서가 오기도 한다.
            LOGGER.error("공공데이터 응답을 읽지 못했다: target={}", target, e);
            throw new BadRequestException(
                    "공공데이터 응답을 읽지 못했습니다. 서비스키가 올바른지 확인해 주세요.");
        }

        // 서비스키가 거절되면 평소와 다른 모양(OpenAPI_ServiceResponse)으로 사유가 온다.
        JsonNode errorHeader = root.path("OpenAPI_ServiceResponse").path("cmmMsgHeader");
        if (!errorHeader.isMissingNode()) {
            String reason = errorHeader.path("returnAuthMsg").asText(
                    errorHeader.path("errMsg").asText("알 수 없는 오류"));
            LOGGER.error("공공데이터가 요청을 거절했다: target={}, reason={}", target, reason);
            throw new BadRequestException("공공데이터가 요청을 거절했습니다: " + reason
                    + ". 서비스키를 확인해 주세요. 이 API 의 활용신청을 하지 않았을 때도 거절됩니다.");
        }
        return root;
    }

    /**
     * 포털은 서비스키를 "인코딩"과 "디코딩" 두 가지로 보여 준다. 어느 쪽을 넣어도 되게
     * % 가 들어 있으면 이미 인코딩된 것으로 보고 그대로 쓰고, 아니면 여기서 인코딩한다.
     */
    private static String encodeKey(String serviceKey) {
        return serviceKey.contains("%")
                ? serviceKey
                : URLEncoder.encode(serviceKey, StandardCharsets.UTF_8);
    }
}
