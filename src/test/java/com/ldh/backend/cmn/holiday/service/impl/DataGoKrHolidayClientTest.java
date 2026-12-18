package com.ldh.backend.cmn.holiday.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.holiday.dto.PublicHoliday;

/**
 * 공공데이터 응답 해석 검증.
 *
 * 이 API 는 건수에 따라 응답 모양이 달라진다. 0 건이면 items 가 빈 문자열,
 * 1 건이면 item 이 객체, 여러 건이면 배열이다. 세 가지를 모두 확인한다.
 * 네트워크는 타지 않는다.
 */
class DataGoKrHolidayClientTest {

    private DataGoKrHolidayClient client(String serviceKey) {
        return new DataGoKrHolidayClient(new ObjectMapper(),
                "https://example.test/getRestDeInfo", serviceKey);
    }

    @Test
    void 서비스키가_없으면_받아오지_않고_안내한다() {
        DataGoKrHolidayClient client = client("");

        assertThat(client.isConfigured()).isFalse();
        assertThatThrownBy(() -> client.fetch(2027))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("HOLIDAY_SERVICE_KEY");
    }

    @Test
    void 서비스키가_있으면_쓸_수_있는_상태로_본다() {
        assertThat(client("abc123").isConfigured()).isTrue();
    }

    @Test
    void 여러_건이면_배열로_읽는다() {
        String body = """
                {"response":{"header":{"resultCode":"00","resultMsg":"NORMAL SERVICE."},
                "body":{"items":{"item":[
                  {"dateKind":"01","dateName":"1월1일","isHoliday":"Y","locdate":20270101,"seq":1},
                  {"dateKind":"01","dateName":"삼일절","isHoliday":"Y","locdate":20270301,"seq":1}
                ]},"numOfRows":100,"pageNo":1,"totalCount":2}}}
                """;

        List<PublicHoliday> holidays = client("abc123").parse(body, 2027);

        assertThat(holidays).containsExactly(
                new PublicHoliday(LocalDate.of(2027, 1, 1), "1월1일"),
                new PublicHoliday(LocalDate.of(2027, 3, 1), "삼일절"));
    }

    @Test
    void 한_건이면_객체로_와도_읽는다() {
        String body = """
                {"response":{"header":{"resultCode":"00","resultMsg":"NORMAL SERVICE."},
                "body":{"items":{"item":
                  {"dateKind":"01","dateName":"삼일절","isHoliday":"Y","locdate":20270301,"seq":1}
                },"numOfRows":100,"pageNo":1,"totalCount":1}}}
                """;

        List<PublicHoliday> holidays = client("abc123").parse(body, 2027);

        assertThat(holidays).containsExactly(new PublicHoliday(LocalDate.of(2027, 3, 1), "삼일절"));
    }

    @Test
    void 한_건도_없으면_빈_목록을_준다() {
        String body = """
                {"response":{"header":{"resultCode":"00","resultMsg":"NORMAL SERVICE."},
                "body":{"items":"","numOfRows":100,"pageNo":1,"totalCount":0}}}
                """;

        assertThat(client("abc123").parse(body, 2027)).isEmpty();
    }

    @Test
    void 쉬는_날이_아닌_기념일은_걸러낸다() {
        String body = """
                {"response":{"header":{"resultCode":"00","resultMsg":"NORMAL SERVICE."},
                "body":{"items":{"item":[
                  {"dateKind":"02","dateName":"식목일","isHoliday":"N","locdate":20270405,"seq":1},
                  {"dateKind":"01","dateName":"어린이날","isHoliday":"Y","locdate":20270505,"seq":1}
                ]},"numOfRows":100,"pageNo":1,"totalCount":2}}}
                """;

        assertThat(client("abc123").parse(body, 2027))
                .containsExactly(new PublicHoliday(LocalDate.of(2027, 5, 5), "어린이날"));
    }

    @Test
    void 공공데이터가_오류를_주면_그대로_알린다() {
        String body = """
                {"response":{"header":{"resultCode":"30","resultMsg":"SERVICE KEY IS NOT REGISTERED ERROR."},
                "body":{}}}
                """;

        assertThatThrownBy(() -> client("abc123").parse(body, 2027))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("SERVICE KEY IS NOT REGISTERED");
    }

    @Test
    void 서비스키가_거절되면_그_사유를_그대로_알린다() {
        // 실제로 확인한 응답 모양이다. 평소(response.header)와 모양이 다르다.
        String body = """
                {"OpenAPI_ServiceResponse":{"cmmMsgHeader":{
                  "errMsg":"SERVICE_KEY_IS_NOT_REGISTERED_ERROR",
                  "returnAuthMsg":"등록되지 않은 서비스키",
                  "returnReasonCode":"30"}}}
                """;

        assertThatThrownBy(() -> client("abc123").parse(body, 2027))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("등록되지 않은 서비스키")
                .hasMessageContaining("서비스키를 확인");
    }

    @Test
    void JSON_이_아니면_서비스키를_확인하라고_알린다() {
        // 서비스키가 틀리면 JSON 대신 XML 오류문서가 돌아온다.
        String body = "<OpenAPI_ServiceResponse><cmmMsgHeader>"
                + "<returnAuthMsg>SERVICE_KEY_IS_NOT_REGISTERED_ERROR</returnAuthMsg>"
                + "</cmmMsgHeader></OpenAPI_ServiceResponse>";

        assertThatThrownBy(() -> client("abc123").parse(body, 2027))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("서비스키");
    }
}
