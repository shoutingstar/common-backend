package com.ldh.backend.cmn.map.dto;

/** 주소 검색 결과 하나. 좌표는 경위도(EPSG:4326)다. */
public record AddressResponse(String roadAddr, String parcelAddr, String bldNm, double lon, double lat) {
}
