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

import jakarta.validation.Valid;

/** 프로그램(화면 URL) API. 관리자 전용. */
@RestController
@RequestMapping("/api/programs")
public class EgovProgramController {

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
    public ResponseEntity<ProgramResponse> create(@Valid @RequestBody ProgramRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(programService.insertProgram(request));
    }

    @PutMapping("/{programId}")
    public ProgramResponse update(@PathVariable Long programId, @Valid @RequestBody ProgramRequest request) {
        return programService.updateProgram(programId, request);
    }

    @DeleteMapping("/{programId}")
    public ResponseEntity<Void> delete(@PathVariable Long programId) {
        programService.deleteProgram(programId);
        return ResponseEntity.noContent().build();
    }
}
