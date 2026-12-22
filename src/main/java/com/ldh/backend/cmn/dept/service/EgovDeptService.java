package com.ldh.backend.cmn.dept.service;

import java.util.List;

import com.ldh.backend.cmn.dept.dto.DeptRequest;
import com.ldh.backend.cmn.dept.dto.DeptResponse;

/** 부서관리 업무 인터페이스. */
public interface EgovDeptService {

    /** 부서 전체 목록. 정렬순서·이름 차례다. */
    List<DeptResponse> selectDeptList();

    /** 부서 한 건. */
    DeptResponse selectDept(Long deptId);

    /** 부서 등록. 부서코드가 겹치면 409 를 준다. */
    DeptResponse insertDept(DeptRequest request);

    /** 부서 수정. 부서코드가 다른 부서와 겹치면 409 를 준다. */
    DeptResponse updateDept(Long deptId, DeptRequest request);

    /** 부서 삭제. 소속된 사용자가 남아 있으면 400 을 준다. */
    void deleteDept(Long deptId);
}
