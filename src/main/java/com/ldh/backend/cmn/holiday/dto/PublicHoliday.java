package com.ldh.backend.cmn.holiday.dto;

import java.time.LocalDate;

/**
 * 공공데이터에서 받아 온 공휴일 한 건.
 * 저장 형태(HolidayVO)와 떼어 놓아, 외부 응답이 바뀌어도 테이블까지 흔들리지 않게 한다.
 *
 * @param hldyDe 휴일일자
 * @param hldyNm 휴일명 (예: 설날, 임시공휴일)
 */
public record PublicHoliday(LocalDate hldyDe, String hldyNm) {
}
