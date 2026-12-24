package com.ldh.backend.cmn.ntcn.service.impl;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.ntcn.dao.NtcnDAO;
import com.ldh.backend.cmn.ntcn.dto.NtcnListResponse;
import com.ldh.backend.cmn.ntcn.dto.NtcnResponse;
import com.ldh.backend.cmn.ntcn.service.EgovNtcnService;
import com.ldh.backend.cmn.ntcn.vo.NtcnVO;

/** 알림 비즈니스 로직. */
@Service("ntcnService")
@Transactional(readOnly = true)
public class EgovNtcnServiceImpl extends EgovAbstractServiceImpl implements EgovNtcnService {

    /** 한 번에 보여 주는 건수. */
    private static final int LIST_SIZE = 20;

    private final NtcnDAO ntcnDAO;

    public EgovNtcnServiceImpl(NtcnDAO ntcnDAO) {
        this.ntcnDAO = ntcnDAO;
    }

    @Override
    @Transactional
    public void insertNtcn(Long userId, String ntcnSj, String ntcnCn, String linkUrl) {
        NtcnVO ntcn = ntcnOf(ntcnSj, ntcnCn, linkUrl);
        ntcn.setUserId(userId);
        ntcnDAO.insert(ntcn);
    }

    @Override
    @Transactional
    public void insertNtcnForAdmins(Long actorUserId, String ntcnSj, String ntcnCn, String linkUrl) {
        ntcnDAO.insertForAdmins(ntcnOf(ntcnSj, ntcnCn, linkUrl), actorUserId);
    }

    @Override
    public NtcnListResponse selectMyNtcnList(Long userId) {
        return new NtcnListResponse(ntcnDAO.countMyUnread(userId),
                ntcnDAO.selectMyList(userId, LIST_SIZE).stream().map(NtcnResponse::from).toList());
    }

    @Override
    @Transactional
    public NtcnListResponse updateRead(Long userId, Long ntcnId) {
        if (ntcnDAO.updateRead(userId, ntcnId) == 0) {
            throw new NotFoundException("알림을 찾을 수 없습니다.");
        }
        return selectMyNtcnList(userId);
    }

    @Override
    @Transactional
    public NtcnListResponse updateReadUpTo(Long userId, Long lastNtcnId) {
        ntcnDAO.updateReadUpTo(userId, lastNtcnId);
        return selectMyNtcnList(userId);
    }

    private static NtcnVO ntcnOf(String ntcnSj, String ntcnCn, String linkUrl) {
        NtcnVO ntcn = new NtcnVO();
        ntcn.setNtcnSj(ntcnSj);
        ntcn.setNtcnCn(ntcnCn);
        ntcn.setLinkUrl(linkUrl);
        return ntcn;
    }
}
