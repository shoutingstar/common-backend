package com.ldh.backend.cmn.jbps.service;

import java.util.List;

import com.ldh.backend.cmn.jbps.dto.JbpsRequest;
import com.ldh.backend.cmn.jbps.dto.JbpsResponse;

/** 직위관리 업무 인터페이스. */
public interface EgovJbpsService {

    /** 직위 전체 목록. 정렬순서·이름 차례다. */
    List<JbpsResponse> selectJbpsList();

    /** 직위 한 건. */
    JbpsResponse selectJbps(Long jbpsId);

    /** 직위 등록. 직위코드가 겹치면 409 를 준다. */
    JbpsResponse insertJbps(JbpsRequest request);

    /** 직위 수정. 직위코드가 다른 직위와 겹치면 409 를 준다. */
    JbpsResponse updateJbps(Long jbpsId, JbpsRequest request);

    /** 직위 삭제. 쓰는 사용자가 남아 있으면 400 을 준다. */
    void deleteJbps(Long jbpsId);
}
