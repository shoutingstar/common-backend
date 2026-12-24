package com.ldh.backend.cmn.code.service;

import java.util.List;

import com.ldh.backend.cmn.code.dto.CodeDetailRequest;
import com.ldh.backend.cmn.code.dto.CodeDetailResponse;
import com.ldh.backend.cmn.code.dto.CodeNameResponse;
import com.ldh.backend.cmn.code.dto.CodeRequest;
import com.ldh.backend.cmn.code.dto.CodeResponse;

/**
 * 공통코드관리 서비스.
 * 시스템코드(프로그램이 판단에 쓰는 코드)는 이름·설명·정렬순서만 고칠 수 있다.
 */
public interface EgovCodeService {

    List<CodeResponse> selectCodeList();

    CodeResponse insertCode(CodeRequest request);

    CodeResponse updateCode(String codeId, CodeRequest request);

    /** 상세코드가 남아 있으면 지울 수 없다. */
    void deleteCode(String codeId);

    List<CodeDetailResponse> selectDetailList(String codeId);

    /** 선택란에 늘어놓을 이름들. 사용하는 것만 정렬순서대로 준다. */
    List<CodeNameResponse> selectCodeNames(String codeId);

    CodeDetailResponse insertDetail(String codeId, CodeDetailRequest request);

    CodeDetailResponse updateDetail(String codeId, String dtlCd, CodeDetailRequest request);

    void deleteDetail(String codeId, String dtlCd);
}
