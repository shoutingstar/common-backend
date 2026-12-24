package com.ldh.backend.cmn.jbps.service.impl;

import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.jbps.dao.JbpsDAO;
import com.ldh.backend.cmn.jbps.dto.JbpsRequest;
import com.ldh.backend.cmn.jbps.dto.JbpsResponse;
import com.ldh.backend.cmn.jbps.service.EgovJbpsService;
import com.ldh.backend.cmn.jbps.vo.JbpsVO;
import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.exception.DuplicateException;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.workhist.util.WorkHistContext;

/** 직위관리 비즈니스 로직. */
@Service("jbpsService")
@Transactional(readOnly = true)
public class EgovJbpsServiceImpl extends EgovAbstractServiceImpl implements EgovJbpsService {

    private final JbpsDAO jbpsDAO;

    public EgovJbpsServiceImpl(JbpsDAO jbpsDAO) {
        this.jbpsDAO = jbpsDAO;
    }

    @Override
    public List<JbpsResponse> selectJbpsList() {
        return jbpsDAO.selectAll().stream().map(JbpsResponse::from).toList();
    }

    @Override
    public JbpsResponse selectJbps(Long jbpsId) {
        return JbpsResponse.from(getJbpsOrThrow(jbpsId));
    }

    @Override
    @Transactional
    public JbpsResponse insertJbps(JbpsRequest request) {
        WorkHistContext.detail(WorkHistContext.label(request.jbpsNm(), request.jbpsCd()));
        checkJbpsCdNotTaken(request.jbpsCd(), null);

        JbpsVO jbps = new JbpsVO();
        jbps.setJbpsCd(request.jbpsCd());
        jbps.setJbpsNm(request.jbpsNm());
        jbps.setJbpsDc(request.jbpsDc());
        jbps.setJbpsOrdr(request.jbpsOrdrOrZero());
        jbps.setUseYn(request.useYnOrDefault());
        jbpsDAO.insert(jbps);

        leaveaTrace("jbps inserted: " + jbps.getJbpsId() + " " + jbps.getJbpsCd());
        return JbpsResponse.from(getJbpsOrThrow(jbps.getJbpsId()));
    }

    @Override
    @Transactional
    public JbpsResponse updateJbps(Long jbpsId, JbpsRequest request) {
        JbpsVO stored = getJbpsOrThrow(jbpsId);
        WorkHistContext.detail(WorkHistContext.change(
                WorkHistContext.label(stored.getJbpsNm(), stored.getJbpsCd()),
                WorkHistContext.label(request.jbpsNm(), request.jbpsCd())));
        checkJbpsCdNotTaken(request.jbpsCd(), jbpsId);

        JbpsVO jbps = new JbpsVO();
        jbps.setJbpsId(jbpsId);
        jbps.setJbpsCd(request.jbpsCd());
        jbps.setJbpsNm(request.jbpsNm());
        jbps.setJbpsDc(request.jbpsDc());
        jbps.setJbpsOrdr(request.jbpsOrdrOrZero());
        jbps.setUseYn(request.useYnOrDefault());
        jbpsDAO.update(jbps);

        leaveaTrace("jbps updated: " + jbpsId);
        return JbpsResponse.from(getJbpsOrThrow(jbpsId));
    }

    @Override
    @Transactional
    public void deleteJbps(Long jbpsId) {
        JbpsVO stored = getJbpsOrThrow(jbpsId);
        WorkHistContext.detail(WorkHistContext.label(stored.getJbpsNm(), stored.getJbpsCd()));

        // 쓰는 사용자가 남아 있는 직위를 지우면 사용자의 직위가 말없이 사라진다.
        // 사용자를 먼저 다른 직위로 바꾸게 하고, 쓰지 않는 직위는 사용여부를 N 으로 두게 한다.
        int userCnt = jbpsDAO.countUsers(jbpsId);
        if (userCnt > 0) {
            throw new BadRequestException(
                    "이 직위를 쓰는 사용자가 " + userCnt + "명 있습니다. 먼저 사용자의 직위를 바꿔 주세요.");
        }

        jbpsDAO.delete(jbpsId);
        leaveaTrace("jbps deleted: " + jbpsId);
    }

    private JbpsVO getJbpsOrThrow(Long jbpsId) {
        return jbpsDAO.selectById(jbpsId)
                .orElseThrow(() -> new NotFoundException("직위를 찾을 수 없습니다."));
    }

    /** 직위코드는 한 번만 쓸 수 있다. 수정일 때는 자기 자신을 빼고 센다. */
    private void checkJbpsCdNotTaken(String jbpsCd, Long exceptJbpsId) {
        if (jbpsDAO.countByJbpsCd(jbpsCd, exceptJbpsId) > 0) {
            throw new DuplicateException("이미 쓰고 있는 직위코드입니다.");
        }
    }
}
