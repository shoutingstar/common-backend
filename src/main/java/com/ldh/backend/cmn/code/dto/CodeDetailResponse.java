package com.ldh.backend.cmn.code.dto;

import java.time.OffsetDateTime;

import com.ldh.backend.cmn.code.vo.CodeDetailVO;

/** 상세코드 한 건. */
public record CodeDetailResponse(
        String codeId,
        String dtlCd,
        String dtlNm,
        String dtlDc,
        Integer dtlOrdr,
        String useYn,
        OffsetDateTime regDt,
        OffsetDateTime updDt) {

    public static CodeDetailResponse from(CodeDetailVO vo) {
        return new CodeDetailResponse(vo.getCodeId(), vo.getDtlCd(), vo.getDtlNm(), vo.getDtlDc(),
                vo.getDtlOrdr(), vo.getUseYn(), vo.getRegDt(), vo.getUpdDt());
    }
}
