package com.ldh.backend.cmn.holiday.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;

import com.ldh.backend.cmn.holiday.util.HolidayCode;
import com.ldh.backend.cmn.holiday.vo.HolidayVO;

/**
 * 공휴일 응답.
 * 코드값과 함께 한글명도 담아 보낸다. 화면마다 코드표를 들고 있지 않게 하려는 것이다.
 */
public record HolidayResponse(
        Long hldyId,
        LocalDate hldyDe,
        String hldyNm,
        String hldySeCd,
        String hldySeNm,
        String hldyDc,
        String srcSeCd,
        String srcSeNm,
        String useYn,
        OffsetDateTime regDt,
        OffsetDateTime updDt) {

    public static HolidayResponse from(HolidayVO holiday) {
        return new HolidayResponse(
                holiday.getHldyId(),
                holiday.getHldyDe(),
                holiday.getHldyNm(),
                holiday.getHldySeCd(),
                HolidayCode.seName(holiday.getHldySeCd()),
                holiday.getHldyDc(),
                holiday.getSrcSeCd(),
                HolidayCode.srcName(holiday.getSrcSeCd()),
                holiday.getUseYn(),
                holiday.getRegDt(),
                holiday.getUpdDt());
    }
}
