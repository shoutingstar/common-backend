package com.ldh.backend.cmn.administcode.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ldh.backend.cmn.administcode.dto.LegalDong;
import com.ldh.backend.cmn.exception.BadRequestException;

/** 법정동코드 응답 해석과 나눠 받기를 확인한다. 네트워크는 타지 않는다. */
class DataGoKrLegalDongClientTest {

    /** 준비한 응답을 쪽 차례대로 돌려준다. */
    private DataGoKrLegalDongClient client(String... pages) {
        return new DataGoKrLegalDongClient(new ObjectMapper(), "https://example.test/list", "abc123") {
            @Override
            String fetchPage(int pageNo) {
                return pages[pageNo - 1];
            }
        };
    }

    private static String page(int totalCount, String rows) {
        return """
                {"StanReginCd":[
                  {"head":[{"totalCount":%d},{"numOfRows":"1000","pageNo":"1","type":"JSON"},
                           {"RESULT":{"resultCode":"INFO-0","resultMsg":"NOMAL SERVICE"}}]},
                  {"row":[%s]}]}
                """.formatted(totalCount, rows);
    }

    private static String row(String code, String name, String upper, String creatDe) {
        return """
                {"region_cd":"%s","locatadd_nm":"%s","locathigh_cd":"%s","adpt_de":"%s"}
                """.formatted(code, name, upper, creatDe);
    }

    @Test
    void 코드_지역명_상위코드_생성일을_읽는다() {
        assertThat(client(page(2,
                row("1100000000", "서울특별시", "0000000000", "19880423") + ","
                        + row("1111000000", "서울특별시 종로구", "1100000000", ""))).fetchAll())
                .containsExactly(
                        new LegalDong("1100000000", "서울특별시", null, LocalDate.of(1988, 4, 23)),
                        new LegalDong("1111000000", "서울특별시 종로구", "1100000000", null));
    }

    @Test
    void 여러_쪽을_이어_받는다() {
        String first = IntStream.range(0, 1000)
                .mapToObj(i -> row(String.valueOf(1100000000L + i), "지역" + i, "0000000000", ""))
                .collect(Collectors.joining(","));

        assertThat(client(page(1001, first), page(1001, row("2600000000", "부산광역시", "0000000000", "")))
                .fetchAll()).hasSize(1001);
    }

    /** 덜 받은 채로 넘기면 받지 못한 코드가 폐지로 처리된다. */
    @Test
    void 전체_건수보다_적게_받으면_넘기지_않는다() {
        assertThatThrownBy(() -> client(
                page(3, row("1100000000", "서울특별시", "0000000000", "")), page(3, "")).fetchAll())
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("빠짐없이");
    }

    @Test
    void 읽지_못하는_줄이_있으면_넘기지_않는다() {
        assertThatThrownBy(() -> client(page(1, row("11", "서울특별시", "0000000000", ""))).fetchAll())
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void 자료가_없다는_응답은_사유를_보여준다() {
        assertThatThrownBy(() -> client(
                "{\"RESULT\":{\"resultCode\":\"INFO-3\",\"resultMsg\":\"NODATA_ERROR\"}}").fetchAll())
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("NODATA_ERROR");
    }

    /** 활용신청을 하지 않은 키로 부르면 실제로 이 응답이 온다. */
    @Test
    void 활용신청을_하지_않았으면_안내한다() {
        assertThatThrownBy(() -> client("""
                {"OpenAPI_ServiceResponse":{"cmmMsgHeader":{"errMsg":"SERVICE_KEY_IS_NOT_REGISTERED_ERROR",
                "returnAuthMsg":"등록되지 않은 서비스키","returnReasonCode":"30"}}}
                """).fetchAll())
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("등록되지 않은 서비스키")
                .hasMessageContaining("활용신청");
    }

    @Test
    void 서비스키가_없으면_받아오지_않는다() {
        DataGoKrLegalDongClient client =
                new DataGoKrLegalDongClient(new ObjectMapper(), "https://example.test/list", "");

        assertThat(client.isConfigured()).isFalse();
        assertThatThrownBy(client::fetchAll).isInstanceOf(BadRequestException.class);
    }
}
