package com.ldh.backend.cmn.accesshist.service;

import com.ldh.backend.cmn.accesshist.dto.AccessHistExcel;
import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;
import com.ldh.backend.cmn.accesshist.dto.PageAccessHistResponse;

/** 페이지 접속이력 업무 인터페이스. */
public interface EgovPageAccessHistService {

    /**
     * 화면을 연 것을 기록한다.
     * 이름과 권한은 화면이 보낸 값이 아니라 서버가 경로와 사용자로 정한다.
     */
    void insertPageAccess(Long userId, String pageUrl, String accessIp);

    /** 조건에 맞는 이력을 한 쪽씩 조회한다. */
    AccessHistPageResponse<PageAccessHistResponse> selectPageAccessHistList(AccessHistSearchRequest request);

    /** 조건에 맞는 이력 전체를 엑셀(.xlsx) 로 만든다. */
    AccessHistExcel selectPageAccessHistExcel(AccessHistSearchRequest request);
}
