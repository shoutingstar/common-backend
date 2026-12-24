package com.ldh.backend.cmn.authhist.service;

import com.ldh.backend.cmn.accesshist.dto.AccessHistExcel;
import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;
import com.ldh.backend.cmn.authhist.dto.AuthChgHistResponse;
import com.ldh.backend.cmn.user.vo.UserVO;

/** 권한변경이력 업무 인터페이스. */
public interface EgovAuthChgHistService {

    /** 권한을 바꾼 일을 적는다. 권한 변경과 같은 트랜잭션에서 부른다. 한쪽만 남으면 안 된다. */
    void insertAuthChg(Long adminUserId, UserVO before, UserVO after, String prcsRsn, String accessIp);

    /** 권한변경이력 한 쪽. 기간과 계정권한(바뀌기 전이나 후)으로 찾는다. */
    AccessHistPageResponse<AuthChgHistResponse> selectAuthChgHistList(AccessHistSearchRequest request);

    /** 조건에 맞는 권한변경이력 전체를 엑셀(.xlsx) 로 만든다. */
    AccessHistExcel selectAuthChgHistExcel(AccessHistSearchRequest request);
}
