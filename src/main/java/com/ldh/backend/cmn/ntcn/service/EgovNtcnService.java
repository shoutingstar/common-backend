package com.ldh.backend.cmn.ntcn.service;

import com.ldh.backend.cmn.ntcn.dto.NtcnListResponse;

/**
 * 알림 서비스.
 *
 * 보내는 쪽은 알릴 일과 같은 트랜잭션에서 부른다. 그 일이 취소되면 알림도 함께 사라진다.
 */
public interface EgovNtcnService {

    /**
     * 한 사람에게 알린다.
     *
     * @param ntcnCn  덧붙일 내용. 없으면 null
     * @param linkUrl 누르면 갈 화면 경로 (cmn_program.program_url)
     */
    void insertNtcn(Long userId, String ntcnSj, String ntcnCn, String linkUrl);

    /** 정상 계정인 관리자 모두에게 알린다. 그 일을 한 본인(actorUserId)은 뺀다. */
    void insertNtcnForAdmins(Long actorUserId, String ntcnSj, String ntcnCn, String linkUrl);

    /** 내 최근 알림과 읽지 않은 수. */
    NtcnListResponse selectMyNtcnList(Long userId);

    /** 하나를 읽음으로 바꾸고 바뀐 목록을 돌려준다. 내 알림이 아니면 404. */
    NtcnListResponse updateRead(Long userId, Long ntcnId);

    /** 화면에 보이던 가장 최근 알림(lastNtcnId)까지만 읽음으로 바꾼다. 그 뒤에 온 것은 아직 보지 못했다. */
    NtcnListResponse updateReadUpTo(Long userId, Long lastNtcnId);
}
