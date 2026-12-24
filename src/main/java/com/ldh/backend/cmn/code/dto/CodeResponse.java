package com.ldh.backend.cmn.code.dto;

import java.time.OffsetDateTime;

import com.ldh.backend.cmn.code.vo.CodeVO;

/**
 * 공통코드 한 건.
 *
 * @param system    프로그램이 쓰는 코드인지. 참이면 이름·설명·정렬순서만 고칠 수 있다.
 * @param detailCnt 딸린 상세코드 수
 */
public record CodeResponse(
        String codeId,
        String codeNm,
        String codeDc,
        Integer codeOrdr,
        boolean system,
        String useYn,
        Integer detailCnt,
        OffsetDateTime regDt,
        OffsetDateTime updDt) {

    public static CodeResponse from(CodeVO vo) {
        return new CodeResponse(vo.getCodeId(), vo.getCodeNm(), vo.getCodeDc(), vo.getCodeOrdr(),
                "Y".equals(vo.getSysYn()), vo.getUseYn(), vo.getDetailCnt(), vo.getRegDt(), vo.getUpdDt());
    }
}
