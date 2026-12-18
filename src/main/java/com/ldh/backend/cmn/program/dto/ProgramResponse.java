package com.ldh.backend.cmn.program.dto;

import com.ldh.backend.cmn.program.vo.ProgramVO;

/** 프로그램 응답. */
public record ProgramResponse(
        Long programId,
        String programNm,
        String programUrl,
        String programDc,
        String useYn) {

    public static ProgramResponse from(ProgramVO program) {
        return new ProgramResponse(
                program.getProgramId(),
                program.getProgramNm(),
                program.getProgramUrl(),
                program.getProgramDc(),
                program.getUseYn());
    }
}
