package com.ldh.backend.cmn.administcode.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.administcode.dto.AdministCodePageResponse;
import com.ldh.backend.cmn.administcode.dto.AdministCodeRequest;
import com.ldh.backend.cmn.administcode.dto.AdministCodeResponse;
import com.ldh.backend.cmn.administcode.dto.AdministCodeSearchRequest;
import com.ldh.backend.cmn.administcode.dto.AdministCodeSyncResponse;
import com.ldh.backend.cmn.administcode.dto.LegalDong;
import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.exception.DuplicateException;
import com.ldh.backend.cmn.exception.NotFoundException;

/** 행정코드관리 업무 규칙을 인메모리 H2 로 확인한다. 공공데이터 호출은 가짜로 바꿔 끼운다. */
@SpringBootTest
@ActiveProfiles("h2")
@Transactional
class EgovAdministCodeServiceTest {

    private static final LocalDate CREATED = LocalDate.of(1988, 4, 23);
    private static final LegalDong SEOUL = new LegalDong("1100000000", "서울특별시", null, CREATED);
    private static final LegalDong JONGNO =
            new LegalDong("1111000000", "서울특별시 종로구", "1100000000", CREATED);
    private static final LegalDong CHEONGUN =
            new LegalDong("1111010100", "서울특별시 종로구 청운동", "1111000000", CREATED);

    @Autowired
    private EgovAdministCodeService administCodeService;

    @MockitoBean
    private LegalDongClient legalDongClient;

    private AdministCodeSyncResponse sync(LegalDong... regions) {
        given(legalDongClient.fetchAll()).willReturn(List.of(regions));
        return administCodeService.syncLegalDong();
    }

    private AdministCodePageResponse search(String zoneSeCd, String keyword, String useYn) {
        return administCodeService.selectAdministCodeList(
                new AdministCodeSearchRequest(zoneSeCd, keyword, useYn, null, null));
    }

    private AdministCodeResponse find(String zoneSeCd, String zoneCd) {
        return search(zoneSeCd, zoneCd, null).content().get(0);
    }

    private static AdministCodeRequest request(String se, String cd, String nm, String upper) {
        return new AdministCodeRequest(se, cd, nm, upper, null, null, "Y");
    }

    /** 저장된 값을 그대로 두고 사용여부만 바꾼 요청. */
    private static AdministCodeRequest withUseYn(AdministCodeResponse c, String useYn) {
        return new AdministCodeRequest(c.zoneSeCd(), c.zoneCd(), c.zoneNm(), c.upperZoneCd(),
                c.creatDe(), c.ablDe(), useYn);
    }

    @Test
    void 처음_동기화하면_모두_넣고_다시_하면_바뀌지_않는다() {
        assertThat(sync(SEOUL, JONGNO, CHEONGUN)).isEqualTo(new AdministCodeSyncResponse(3, 3, 0, 0));
        assertThat(sync(SEOUL, JONGNO, CHEONGUN)).isEqualTo(new AdministCodeSyncResponse(3, 0, 0, 0));

        AdministCodeResponse saved = find("01", "1111010100");
        assertThat(saved.zoneNm()).isEqualTo("서울특별시 종로구 청운동");
        assertThat(saved.upperZoneCd()).isEqualTo("1111000000");
        assertThat(saved.creatDe()).isEqualTo(CREATED);
        assertThat(saved.srcSeNm()).isEqualTo("공공데이터");
    }

    @Test
    void 한_문장에_담는_건수를_넘어도_모두_반영한다() {
        LegalDong[] regions = IntStream.range(0, 1201)
                .mapToObj(i -> new LegalDong(String.valueOf(3000000000L + i), "지역" + i, null, null))
                .toArray(LegalDong[]::new);

        assertThat(sync(regions).inserted()).isEqualTo(1201);
        assertThat(sync(SEOUL)).isEqualTo(new AdministCodeSyncResponse(1, 1, 0, 1201));
    }

    @Test
    void 이름이_바뀌면_고치고_빠진_코드는_폐지로_둔다() {
        sync(SEOUL, JONGNO, CHEONGUN);

        AdministCodeSyncResponse result = sync(SEOUL,
                new LegalDong("1111000000", "서울특별시 새종로구", "1100000000", CREATED));

        assertThat(result).isEqualTo(new AdministCodeSyncResponse(2, 0, 1, 1));
        assertThat(find("01", "1111000000").zoneNm()).isEqualTo("서울특별시 새종로구");
        AdministCodeResponse abolished = find("01", "1111010100");
        assertThat(abolished.useYn()).isEqualTo("N");
        assertThat(abolished.ablDe()).isEqualTo(LocalDate.now());

        // 이미 폐지로 둔 것을 또 세지 않는다
        assertThat(sync(SEOUL, new LegalDong("1111000000", "서울특별시 새종로구", "1100000000", CREATED))
                .abolished()).isZero();
        // 다시 내려오면 살아난다
        sync(SEOUL, JONGNO, CHEONGUN);
        assertThat(find("01", "1111010100").useYn()).isEqualTo("Y");
        assertThat(find("01", "1111010100").ablDe()).isNull();
    }

    @Test
    void 관리자가_꺼_둔_코드는_동기화가_되살리지_않는다() {
        sync(SEOUL);
        AdministCodeResponse seoul = find("01", "1100000000");
        administCodeService.updateAdministCode(seoul.administCodeId(), withUseYn(seoul, "N"));

        sync(new LegalDong("1100000000", "서울시", null, CREATED));

        assertThat(find("01", "1100000000").zoneNm()).isEqualTo("서울시");
        assertThat(find("01", "1100000000").useYn()).isEqualTo("N");
    }

    @Test
    void 직접_등록한_코드는_동기화가_폐지하지_않는다() {
        administCodeService.insertAdministCode(request("01", "9900000000", "시험특별시", null));
        administCodeService.insertAdministCode(request("02", "9911000000", "시험특별시 행정구", null));

        assertThat(sync(SEOUL).abolished()).isZero();
        assertThat(find("01", "9900000000").useYn()).isEqualTo("Y");
        assertThat(find("02", "9911000000").useYn()).isEqualTo("Y");
    }

    @Test
    void 받아온_것이_없으면_아무것도_바꾸지_않는다() {
        sync(SEOUL);

        assertThatThrownBy(() -> sync()).isInstanceOf(BadRequestException.class);
        assertThat(find("01", "1100000000").useYn()).isEqualTo("Y");
    }

    @Test
    void 공공데이터에서_받은_코드는_사용여부만_바꾸고_지울_수_없다() {
        sync(SEOUL);
        AdministCodeResponse seoul = find("01", "1100000000");

        assertThatThrownBy(() -> administCodeService.updateAdministCode(seoul.administCodeId(),
                new AdministCodeRequest("01", "1100000000", "서울", null, CREATED, null, "Y")))
                .isInstanceOf(BadRequestException.class).hasMessageContaining("사용여부만");
        assertThatThrownBy(() -> administCodeService.deleteAdministCode(seoul.administCodeId()))
                .isInstanceOf(BadRequestException.class).hasMessageContaining("지울 수 없습니다");
    }

    @Test
    void 행정동을_등록하고_고치고_지운다() {
        sync(SEOUL, JONGNO);

        // 상위코드는 법정동에 있는 시·군·구를 그대로 쓴다
        AdministCodeResponse created = administCodeService.insertAdministCode(
                request("02", "1111051500", "서울특별시 종로구 청운효자동", "1111000000"));
        assertThat(created.zoneSeNm()).isEqualTo("행정동");
        assertThat(created.srcSeNm()).isEqualTo("직접등록");

        AdministCodeResponse updated = administCodeService.updateAdministCode(created.administCodeId(),
                request("02", "1111051500", "서울특별시 종로구 청운동", ""));
        assertThat(updated.zoneNm()).isEqualTo("서울특별시 종로구 청운동");
        assertThat(updated.upperZoneCd()).isNull();

        administCodeService.deleteAdministCode(created.administCodeId());
        assertThatThrownBy(() -> administCodeService.selectAdministCode(created.administCodeId()))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void 같은_구분에_같은_코드는_한_번만_등록한다() {
        administCodeService.insertAdministCode(request("02", "9911000000", "시험구", null));

        assertThatThrownBy(() -> administCodeService.insertAdministCode(
                request("02", "9911000000", "다른구", null))).isInstanceOf(DuplicateException.class);
        // 법정동과 행정동은 같은 코드값을 쓸 수 있다
        assertThat(administCodeService.insertAdministCode(request("01", "9911000000", "시험구", null)))
                .isNotNull();
    }

    @Test
    void 앞뒤가_맞지_않는_값은_거절한다() {
        assertThatThrownBy(() -> administCodeService.insertAdministCode(
                request("09", "9911000000", "시험구", null))).hasMessageContaining("구분");
        assertThatThrownBy(() -> administCodeService.insertAdministCode(
                request("02", "9911000000", "시험구", "9911000000"))).hasMessageContaining("자기 자신");
        assertThatThrownBy(() -> administCodeService.insertAdministCode(
                request("02", "9911000000", "시험구", "9900000000"))).hasMessageContaining("등록되어 있지");
        assertThatThrownBy(() -> administCodeService.insertAdministCode(new AdministCodeRequest(
                "02", "9911000000", "시험구", null, CREATED, CREATED.minusDays(1), "N")))
                .hasMessageContaining("폐지일");
        assertThatThrownBy(() -> administCodeService.insertAdministCode(new AdministCodeRequest(
                "02", "9911000000", "시험구", null, CREATED, LocalDate.now(), "Y")))
                .hasMessageContaining("폐지된");
    }

    @Test
    void 코드값은_바꿀_수_없고_하위가_있으면_지울_수_없다() {
        AdministCodeResponse upper = administCodeService.insertAdministCode(
                request("01", "9900000000", "시험특별시", null));
        administCodeService.insertAdministCode(request("02", "9911000000", "시험특별시 시험구", "9900000000"));

        assertThatThrownBy(() -> administCodeService.updateAdministCode(upper.administCodeId(),
                request("01", "9800000000", "시험특별시", null))).hasMessageContaining("바꿀 수 없습니다");
        assertThatThrownBy(() -> administCodeService.deleteAdministCode(upper.administCodeId()))
                .isInstanceOf(BadRequestException.class).hasMessageContaining("1건");
    }

    @Test
    void 구분_지역명_코드_앞자리_사용여부로_찾는다() {
        sync(SEOUL, JONGNO, CHEONGUN);
        administCodeService.insertAdministCode(request("02", "1111051500", "서울특별시 종로구 청운효자동", null));

        assertThat(search("01", "종로", null).totalCount()).isEqualTo(2);
        assertThat(search("02", "종로", null).totalCount()).isEqualTo(1);
        assertThat(search(null, "청운", null).totalCount()).isEqualTo(2);
        assertThat(search("01", "1111", null).totalCount()).isEqualTo(2);
        assertThat(search("01", null, "N").totalCount()).isZero();
        // LIKE 특수문자는 글자 그대로 찾는다
        assertThat(search("01", "%", null).totalCount()).isZero();
    }
}
