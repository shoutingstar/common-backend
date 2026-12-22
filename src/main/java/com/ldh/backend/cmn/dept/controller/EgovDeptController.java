package com.ldh.backend.cmn.dept.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ldh.backend.cmn.dept.dto.DeptRequest;
import com.ldh.backend.cmn.dept.dto.DeptResponse;
import com.ldh.backend.cmn.dept.service.EgovDeptService;

import jakarta.validation.Valid;

/**
 * 부서관리 API.
 * 경로 전체가 관리자 전용이라 WebMvcConfig 의 adminInterceptor 가 막는다.
 */
@RestController
@RequestMapping("/api/depts")
public class EgovDeptController {

    private final EgovDeptService deptService;

    public EgovDeptController(EgovDeptService deptService) {
        this.deptService = deptService;
    }

    @GetMapping
    public List<DeptResponse> list() {
        return deptService.selectDeptList();
    }

    @GetMapping("/{deptId}")
    public DeptResponse detail(@PathVariable Long deptId) {
        return deptService.selectDept(deptId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DeptResponse create(@Valid @RequestBody DeptRequest request) {
        return deptService.insertDept(request);
    }

    @PutMapping("/{deptId}")
    public DeptResponse update(@PathVariable Long deptId, @Valid @RequestBody DeptRequest request) {
        return deptService.updateDept(deptId, request);
    }

    @DeleteMapping("/{deptId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long deptId) {
        deptService.deleteDept(deptId);
    }
}
