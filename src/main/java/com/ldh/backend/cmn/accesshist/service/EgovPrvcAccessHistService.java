package com.ldh.backend.cmn.accesshist.service;

import com.ldh.backend.cmn.accesshist.dto.AccessHistExcel;
import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;
import com.ldh.backend.cmn.accesshist.dto.PrvcAccessHistResponse;
import com.ldh.backend.cmn.accesshist.vo.PrvcAccessHistVO;

/** 개인정보 접속이력 업무 인터페이스. */
public interface EgovPrvcAccessHistService {

    /**
     * 개인정보를 다룬 것을 기록한다.
     * hist 에는 결과·처리유형·처리건수·대상자·실패사유·IP 를 담아 준다. 접속자와 메뉴 이름은 여기서 채운다.
     *
     * @param trgtUserId 한 명을 다룬 요청이면 그 사용자 번호. 주면 대상자도 여기서 채운다. 아니면 null
     */
    void insertPrvcAccess(Long userId, String pageUrl, Long trgtUserId, PrvcAccessHistVO hist);

    /** 조건에 맞는 이력을 한 쪽씩 조회한다. */
    AccessHistPageResponse<PrvcAccessHistResponse> selectPrvcAccessHistList(AccessHistSearchRequest request);

    /** 조건에 맞는 이력 전체를 엑셀(.xlsx) 로 만든다. */
    AccessHistExcel selectPrvcAccessHistExcel(AccessHistSearchRequest request);
}
