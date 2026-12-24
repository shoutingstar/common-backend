package com.ldh.backend.cmn.administcode.dto;

import java.time.LocalDate;

/**
 * 공공데이터에서 받아 온 법정동 한 건.
 *
 * @param zoneCd      법정동코드 10자리
 * @param zoneNm      시·도부터 적은 지역명 (예: 서울특별시 종로구 청운동)
 * @param upperZoneCd 상위 법정동코드. 시·도는 null
 * @param creatDe     생성일. 알려 주지 않으면 null
 */
public record LegalDong(String zoneCd, String zoneNm, String upperZoneCd, LocalDate creatDe) {
}
