package com.ldh.backend.cmn.program.service;

import java.util.List;

import com.ldh.backend.cmn.program.dto.ProgramRequest;
import com.ldh.backend.cmn.program.dto.ProgramResponse;

/** 프로그램(화면 URL) 관리 서비스 인터페이스. */
public interface EgovProgramService {

    List<ProgramResponse> selectProgramList();

    ProgramResponse selectProgram(Long programId);

    ProgramResponse insertProgram(ProgramRequest request);

    ProgramResponse updateProgram(Long programId, ProgramRequest request);

    /** 프로그램 삭제. 이 프로그램을 쓰는 메뉴가 있으면 거부한다. */
    void deleteProgram(Long programId);
}
