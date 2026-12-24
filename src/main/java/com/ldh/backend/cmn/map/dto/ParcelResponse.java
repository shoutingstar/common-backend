package com.ldh.backend.cmn.map.dto;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * 연속지적도의 필지 하나.
 *
 * @param pnu       필지 고유번호 19자리
 * @param jibun     지번. 브이월드가 지목을 붙여 준다 (예: 2-1대)
 * @param jiga      개별공시지가 (원/㎡). 없는 필지는 null
 * @param gosiYear  공시지가 기준년
 * @param gosiMonth 공시지가 기준월
 * @param geometry  필지 경계 GeoJSON (EPSG:4326)
 */
public record ParcelResponse(String pnu, String jibun, String addr, Long jiga, String gosiYear,
        String gosiMonth, JsonNode geometry) {
}
