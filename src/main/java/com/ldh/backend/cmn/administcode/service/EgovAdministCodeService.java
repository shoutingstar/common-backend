package com.ldh.backend.cmn.administcode.service;

import com.ldh.backend.cmn.administcode.dto.AdministCodePageResponse;
import com.ldh.backend.cmn.administcode.dto.AdministCodeRequest;
import com.ldh.backend.cmn.administcode.dto.AdministCodeResponse;
import com.ldh.backend.cmn.administcode.dto.AdministCodeSearchRequest;
import com.ldh.backend.cmn.administcode.dto.AdministCodeSyncResponse;

/** 행정코드관리 서비스. */
public interface EgovAdministCodeService {

    AdministCodePageResponse selectAdministCodeList(AdministCodeSearchRequest search);

    AdministCodeResponse selectAdministCode(Long administCodeId);

    AdministCodeResponse insertAdministCode(AdministCodeRequest request);

    /** 공공데이터에서 받은 코드는 사용여부만 바꿀 수 있다. */
    AdministCodeResponse updateAdministCode(Long administCodeId, AdministCodeRequest request);

    /** 직접 등록한 코드만 지운다. */
    void deleteAdministCode(Long administCodeId);

    /** 공공데이터의 법정동 전체와 맞춘다. */
    AdministCodeSyncResponse syncLegalDong();

    boolean isSyncAvailable();
}
