package com.ldh.backend.cmn.workauth.service;

import java.util.List;

import com.ldh.backend.cmn.workauth.dto.WorkAuthRequest;
import com.ldh.backend.cmn.workauth.dto.WorkAuthResponse;

/** 업무권한관리 업무 인터페이스. */
public interface EgovWorkAuthService {

    /** 업무권한 전체 목록. 정렬순서·이름 차례다. */
    List<WorkAuthResponse> selectWorkAuthList();

    /** 업무권한 한 건. */
    WorkAuthResponse selectWorkAuth(Long workAuthId);

    /** 업무권한 등록. 업무권한코드가 겹치면 409 를 준다. */
    WorkAuthResponse insertWorkAuth(WorkAuthRequest request);

    /** 업무권한 수정. 업무권한코드가 다른 업무권한과 겹치면 409 를 준다. */
    WorkAuthResponse updateWorkAuth(Long workAuthId, WorkAuthRequest request);

    /** 업무권한 삭제. 쓰는 사용자가 남아 있으면 400 을 준다. */
    void deleteWorkAuth(Long workAuthId);
}
