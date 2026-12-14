package com.ldh.backend.cmn.service.impl;

import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.dto.ProgramRequest;
import com.ldh.backend.cmn.dto.ProgramResponse;
import com.ldh.backend.cmn.exception.DuplicateException;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.mapper.ProgramMapper;
import com.ldh.backend.cmn.service.EgovProgramService;
import com.ldh.backend.cmn.vo.ProgramVO;

/** 프로그램(화면 URL) 관리 비즈니스 로직. */
@Service("programService")
@Transactional(readOnly = true)
public class EgovProgramServiceImpl extends EgovAbstractServiceImpl implements EgovProgramService {

    private final ProgramMapper programMapper;

    public EgovProgramServiceImpl(ProgramMapper programMapper) {
        this.programMapper = programMapper;
    }

    @Override
    public List<ProgramResponse> selectProgramList() {
        return programMapper.selectAll().stream().map(ProgramResponse::from).toList();
    }

    @Override
    public ProgramResponse selectProgram(Long programId) {
        return ProgramResponse.from(getProgramOrThrow(programId));
    }

    @Override
    @Transactional
    public ProgramResponse insertProgram(ProgramRequest request) {
        if (programMapper.countByUrl(request.programUrl(), null) > 0) {
            throw new DuplicateException("이미 등록된 프로그램 URL 입니다.");
        }
        ProgramVO program = new ProgramVO();
        apply(program, request);
        programMapper.insert(program);
        leaveaTrace("program inserted: programId=" + program.getProgramId());
        return ProgramResponse.from(getProgramOrThrow(program.getProgramId()));
    }

    @Override
    @Transactional
    public ProgramResponse updateProgram(Long programId, ProgramRequest request) {
        getProgramOrThrow(programId);
        if (programMapper.countByUrl(request.programUrl(), programId) > 0) {
            throw new DuplicateException("이미 등록된 프로그램 URL 입니다.");
        }
        ProgramVO program = new ProgramVO();
        program.setProgramId(programId);
        apply(program, request);
        programMapper.update(program);
        leaveaTrace("program updated: programId=" + programId);
        return ProgramResponse.from(getProgramOrThrow(programId));
    }

    @Override
    @Transactional
    public void deleteProgram(Long programId) {
        getProgramOrThrow(programId);
        int using = programMapper.countMenuUsing(programId);
        if (using > 0) {
            throw new DuplicateException("이 프로그램을 쓰는 메뉴가 " + using + "건 있어 삭제할 수 없습니다.");
        }
        programMapper.delete(programId);
        leaveaTrace("program deleted: programId=" + programId);
    }

    private void apply(ProgramVO program, ProgramRequest request) {
        program.setProgramNm(request.programNm());
        program.setProgramUrl(request.programUrl());
        program.setProgramDc(request.programDc());
        program.setUseYn(request.useYnOrDefault());
    }

    private ProgramVO getProgramOrThrow(Long programId) {
        return programMapper.selectById(programId)
                .orElseThrow(() -> new NotFoundException("프로그램을 찾을 수 없습니다."));
    }
}
