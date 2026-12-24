package com.ldh.backend.cmn.workhist.dto;

/**
 * 이력으로 남길 일 하나. 누가 했는지와 메뉴·페이지 이름은 서비스가 채운다.
 *
 * @param pageUrl  화면 경로. 사용자 업무인지 관리자 업무인지도 이것으로 가른다
 * @param trgtInfo 다룬 사용자. 사용자를 다룬 일이 아니면 null
 * @param failRsn  실패사유. 성공이면 null
 */
public record WorkHistRecord(
        String pageUrl,
        String infoSeCd,
        String workTypeCd,
        String workCn,
        String trgtInfo,
        String accessIp,
        boolean success,
        String failRsn) {
}
