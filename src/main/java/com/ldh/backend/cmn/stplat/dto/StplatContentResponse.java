package com.ldh.backend.cmn.stplat.dto;

import java.time.LocalDate;

import com.ldh.backend.cmn.stplat.vo.StplatVO;

/** 약관 버전 하나의 내용. 동의를 받는 화면과 약관관리의 내용 보기가 함께 쓴다. */
public record StplatContentResponse(
        Long stplatId,
        String stplatNm,
        Integer verNo,
        String stplatCn,
        boolean esntl,
        LocalDate aplcDe) {

    public static StplatContentResponse from(StplatVO vo) {
        return new StplatContentResponse(vo.getStplatId(), vo.getStplatNm(), vo.getVerNo(), vo.getStplatCn(),
                "Y".equals(vo.getEsntlYn()), vo.getAplcDe());
    }
}
