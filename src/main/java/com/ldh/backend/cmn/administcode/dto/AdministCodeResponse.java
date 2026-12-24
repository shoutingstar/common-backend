package com.ldh.backend.cmn.administcode.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;

import com.ldh.backend.cmn.administcode.util.AdministCodeType;
import com.ldh.backend.cmn.administcode.vo.AdministCodeVO;

/** 행정코드 응답. */
public record AdministCodeResponse(
        Long administCodeId,
        String zoneSeCd,
        String zoneSeNm,
        String zoneCd,
        String zoneNm,
        String upperZoneCd,
        LocalDate creatDe,
        LocalDate ablDe,
        String srcSeCd,
        String srcSeNm,
        String useYn,
        OffsetDateTime regDt,
        OffsetDateTime updDt) {

    public static AdministCodeResponse from(AdministCodeVO vo) {
        return new AdministCodeResponse(
                vo.getAdministCodeId(),
                vo.getZoneSeCd(),
                AdministCodeType.seName(vo.getZoneSeCd()),
                vo.getZoneCd(),
                vo.getZoneNm(),
                vo.getUpperZoneCd(),
                vo.getCreatDe(),
                vo.getAblDe(),
                vo.getSrcSeCd(),
                AdministCodeType.srcName(vo.getSrcSeCd()),
                vo.getUseYn(),
                vo.getRegDt(),
                vo.getUpdDt());
    }
}
