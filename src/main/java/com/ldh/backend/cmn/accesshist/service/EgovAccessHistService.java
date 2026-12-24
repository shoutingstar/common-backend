package com.ldh.backend.cmn.accesshist.service;

import com.ldh.backend.cmn.accesshist.dto.AccessHistExcel;
import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.accesshist.dto.AccessHistResponse;
import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;
import com.ldh.backend.cmn.user.vo.UserVO;

/** 로그인 이력 업무 인터페이스. */
public interface EgovAccessHistService {

    /** 로그인 성공을 기록한다. */
    void insertLoginSuccess(UserVO user, String accessIp);

    /**
     * 로그인 실패를 기록한다.
     * user 는 아이디를 찾지 못했으면 null 이다. 그때도 시도한 아이디는 남긴다.
     */
    void insertLoginFail(String loginId, UserVO user, String failRsn, String accessIp);

    /** 로그아웃 일시를 찍는다. 아직 닫히지 않은 가장 최근 성공 이력 한 건이 대상이다. */
    void updateLogoutDt(Long userId);

    /** 조건에 맞는 이력을 한 쪽씩 조회한다. */
    AccessHistPageResponse<AccessHistResponse> selectAccessHistList(AccessHistSearchRequest request);

    /**
     * 조건에 맞는 이력 전체를 엑셀(.xlsx) 로 만든다.
     * 화면에 보이는 쪽이 아니라 조건에 맞는 전부를 담는다.
     */
    AccessHistExcel selectAccessHistExcel(AccessHistSearchRequest request);
}
