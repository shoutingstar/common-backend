package com.ldh.backend.cmn.authhist.service;

import com.ldh.backend.cmn.accesshist.dto.AccessHistExcel;
import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;
import com.ldh.backend.cmn.authhist.dto.UseAplyHistResponse;
import com.ldh.backend.cmn.authhist.dto.UseAplyRsltRequest;

/** 이용 신청의 접수·처리와 이력 조회 업무 인터페이스. */
public interface EgovUseAplyHistService {

    /** 신청을 접수한다. 이름·부서·담당 업무·업무권한은 방금 저장한 사용자에서 읽는다. */
    void insertUseAply(Long userId, String aplyAuthCd, String accessIp);

    /**
     * 신청을 승인하거나 반려한다. 승인하면 신청한 권한이 붙고 로그인할 수 있게 된다.
     * 이미 처리된 신청이면 409, 사유 없이 반려하면 400 을 준다.
     */
    UseAplyHistResponse updateAprvRslt(Long adminUserId, Long useAplyHistId, UseAplyRsltRequest request,
            String accessIp);

    /** 이용신청이력 한 쪽. 기간·신청 계정권한·승인 결과로 찾는다. */
    AccessHistPageResponse<UseAplyHistResponse> selectUseAplyHistList(AccessHistSearchRequest request);

    /** 조건에 맞는 이용신청이력 전체를 엑셀(.xlsx) 로 만든다. */
    AccessHistExcel selectUseAplyHistExcel(AccessHistSearchRequest request);
}
