package com.ldh.backend.cmn.stplat.service;

import java.util.Collection;
import java.util.List;

import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.stplat.dto.StplatAgreResponse;
import com.ldh.backend.cmn.stplat.dto.StplatAgreSearchRequest;
import com.ldh.backend.cmn.stplat.dto.StplatContentResponse;
import com.ldh.backend.cmn.stplat.dto.StplatRequest;
import com.ldh.backend.cmn.stplat.dto.StplatResponse;

/**
 * 약관과 동의 기록 서비스.
 *
 * 약관을 고치면 옛 글을 바꾸지 않고 새 버전을 더한다. 시행일이 된 버전은 아무도 고치거나 지우지 못한다.
 * 동의한 글이 나중에 달라지면 무엇에 동의했는지 알 수 없기 때문이다.
 */
public interface EgovStplatService {

    /** 약관관리 목록. 모든 약관의 모든 버전. */
    List<StplatResponse> selectStplatList();

    StplatContentResponse selectStplat(Long stplatId);

    /** 새 약관이나 새 버전을 등록한다. */
    StplatContentResponse insertStplat(StplatRequest request);

    void updateStplat(Long stplatId, StplatRequest request);

    void deleteStplat(Long stplatId);

    /** 약관을 쓰거나 쓰지 않게 한다. 어느 버전의 번호를 주든 그 약관 전체에 적용한다. */
    void updateUseYn(Long stplatId, String useYn);

    /** 회원가입 화면에서 동의받을 약관. */
    List<StplatContentResponse> selectCurrentList();

    /** 로그인한 사람이 지금 대답해야 할 약관. 동의하지 않은 필수 약관이 없으면 비어 있다. */
    List<StplatContentResponse> selectPendingList(Long userId);

    /** 가입 신청에서 받은 동의를 남긴다. 필수 약관이 빠졌으면 400. */
    void insertSignupAgre(Long userId, Collection<Long> agreedStplatIds, String agreIp);

    /** 로그인한 사람의 동의를 남긴다. 필수 약관이 빠졌으면 400. */
    void insertPendingAgre(Long userId, Collection<Long> agreedStplatIds, String agreIp);

    AccessHistPageResponse<StplatAgreResponse> selectAgreList(StplatAgreSearchRequest request);
}
