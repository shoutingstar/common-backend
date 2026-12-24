package com.ldh.backend.cmn.program.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ldh.backend.cmn.program.dto.ProgramRequest;
import com.ldh.backend.cmn.program.dto.ProgramResponse;
import com.ldh.backend.cmn.program.service.EgovProgramService;
import com.ldh.backend.cmn.workhist.annotation.WorkHist;
import com.ldh.backend.cmn.workhist.util.WorkHistCode;

import jakarta.validation.Valid;

/** 프로그램(화면 URL) API. 관리자 전용. */
@RestController
@RequestMapping("/api/programs")
public class EgovProgramController {

    /** 프로그램을 다루는 메뉴관리 화면 경로 (cmn_program.program_url). 업무 이력에 메뉴 이름으로 남는다. */
    private static final String PAGE_URL = "/system/menu";

    private final EgovProgramService programService;

    public EgovProgramController(EgovProgramService programService) {
        this.programService = programService;
    }

    @GetMapping
    public List<ProgramResponse> programs() {
        return programService.selectProgramList();
    }

    @GetMapping("/{programId}")
    public ProgramResponse program(@PathVariable Long programId) {
        return programService.selectProgram(programId);
    }

    @PostMapping
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_PROGRAM, type = WorkHistCode.TYPE_CREATE,
            work = "프로그램 등록")
    public ResponseEntity<ProgramResponse> create(@Valid @RequestBody ProgramRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(programService.insertProgram(request));
    }

    @PutMapping("/{programId}")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_PROGRAM, type = WorkHistCode.TYPE_UPDATE,
            work = "프로그램 수정")
    public ProgramResponse update(@PathVariable Long programId, @Valid @RequestBody ProgramRequest request) {
        return programService.updateProgram(programId, request);
    }

    @DeleteMapping("/{programId}")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_PROGRAM, type = WorkHistCode.TYPE_DELETE,
            work = "프로그램 삭제")
    public ResponseEntity<Void> delete(@PathVariable Long programId) {
        programService.deleteProgram(programId);
        return ResponseEntity.noContent().build();
    }
}
