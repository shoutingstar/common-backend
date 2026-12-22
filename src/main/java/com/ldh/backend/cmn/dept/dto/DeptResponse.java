package com.ldh.backend.cmn.dept.dto;

import com.ldh.backend.cmn.dept.vo.DeptVO;

/** 부서 응답. */
public record DeptResponse(
        Long deptId,
        String deptCd,
        String deptNm,
        String deptDc,
        int deptOrdr,
        String useYn,
        /** 이 부서에 속한 사용자 수. 0 이 아니면 삭제가 막힌다. */
        int userCnt) {

    public static DeptResponse from(DeptVO dept) {
        return new DeptResponse(
                dept.getDeptId(),
                dept.getDeptCd(),
                dept.getDeptNm(),
                dept.getDeptDc(),
                dept.getDeptOrdr(),
                dept.getUseYn(),
                dept.getUserCnt());
    }
}
