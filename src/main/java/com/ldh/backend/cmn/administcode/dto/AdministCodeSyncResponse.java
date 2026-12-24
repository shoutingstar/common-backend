package com.ldh.backend.cmn.administcode.dto;

/**
 * 법정동 동기화 결과.
 *
 * @param fetched   공공데이터에서 받아 온 건수
 * @param inserted  새로 넣은 건수
 * @param updated   이름·상위코드 등이 달라져 고친 건수
 * @param abolished 더는 내려오지 않아 폐지로 바꾼 건수
 */
public record AdministCodeSyncResponse(int fetched, int inserted, int updated, int abolished) {
}
