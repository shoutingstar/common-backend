package com.ldh.backend.cmn.workhist.service;

import com.ldh.backend.cmn.accesshist.dto.AccessHistExcel;
import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;
import com.ldh.backend.cmn.workhist.dto.AdminWorkHistResponse;
import com.ldh.backend.cmn.workhist.dto.UserWorkHistResponse;
import com.ldh.backend.cmn.workhist.dto.WorkHistRecord;

/** 사용자 활동(업무) 이력 업무 인터페이스. */
public interface EgovWorkHistService {

    /**
     * 한 일을 기록한다. 화면 경로에 따라 사용자 업무 또는 관리자 업무로 남는다.
     * 사용자 업무는 성공한 것만 남긴다. 화면에 결과 칸이 없어 실패가 한 일처럼 보이기 때문이다.
     */
    void insertWork(Long userId, WorkHistRecord work);

    /** 사용자 업무이력 한 쪽. 기간과 계정권한으로 찾는다. */
    AccessHistPageResponse<UserWorkHistResponse> selectUserWorkHistList(AccessHistSearchRequest request);

    /** 조건에 맞는 사용자 업무이력 전체를 엑셀(.xlsx) 로 만든다. */
    AccessHistExcel selectUserWorkHistExcel(AccessHistSearchRequest request);

    /** 관리자 업무이력 한 쪽. 기간과 처리결과로 찾는다. */
    AccessHistPageResponse<AdminWorkHistResponse> selectAdminWorkHistList(AccessHistSearchRequest request);

    /** 조건에 맞는 관리자 업무이력 전체를 엑셀(.xlsx) 로 만든다. */
    AccessHistExcel selectAdminWorkHistExcel(AccessHistSearchRequest request);
}
