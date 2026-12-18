package com.ldh.backend.cmn.holiday.dto;

/**
 * 공공데이터 동기화 결과.
 *
 * @param year      동기화한 연도
 * @param fetched   공공데이터에서 받아 온 공휴일 건수
 * @param savedRows 그중 실제로 넣거나 고친 건수
 */
public record HolidaySyncResponse(int year, int fetched, int savedRows) {
}
