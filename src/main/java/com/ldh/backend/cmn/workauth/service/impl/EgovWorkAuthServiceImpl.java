package com.ldh.backend.cmn.workauth.service.impl;

import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.workauth.dao.WorkAuthDAO;
import com.ldh.backend.cmn.workauth.dto.WorkAuthRequest;
import com.ldh.backend.cmn.workauth.dto.WorkAuthResponse;
import com.ldh.backend.cmn.workauth.service.EgovWorkAuthService;
import com.ldh.backend.cmn.workauth.vo.WorkAuthVO;
import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.exception.DuplicateException;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.workhist.util.WorkHistContext;

/** 업무권한관리 비즈니스 로직. */
@Service("workAuthService")
@Transactional(readOnly = true)
public class EgovWorkAuthServiceImpl extends EgovAbstractServiceImpl implements EgovWorkAuthService {

    private final WorkAuthDAO workAuthDAO;

    public EgovWorkAuthServiceImpl(WorkAuthDAO workAuthDAO) {
        this.workAuthDAO = workAuthDAO;
    }

    @Override
    public List<WorkAuthResponse> selectWorkAuthList() {
        return workAuthDAO.selectAll().stream().map(WorkAuthResponse::from).toList();
    }

    @Override
    public WorkAuthResponse selectWorkAuth(Long workAuthId) {
        return WorkAuthResponse.from(getWorkAuthOrThrow(workAuthId));
    }

    @Override
    @Transactional
    public WorkAuthResponse insertWorkAuth(WorkAuthRequest request) {
        WorkHistContext.detail(WorkHistContext.label(request.workAuthNm(), request.workAuthCd()));
        checkWorkAuthCdNotTaken(request.workAuthCd(), null);

        WorkAuthVO workAuth = new WorkAuthVO();
        workAuth.setWorkAuthCd(request.workAuthCd());
        workAuth.setWorkAuthNm(request.workAuthNm());
        workAuth.setWorkAuthDc(request.workAuthDc());
        workAuth.setWorkAuthOrdr(request.workAuthOrdrOrZero());
        workAuth.setUseYn(request.useYnOrDefault());
        workAuthDAO.insert(workAuth);

        leaveaTrace("workAuth inserted: " + workAuth.getWorkAuthId() + " " + workAuth.getWorkAuthCd());
        return WorkAuthResponse.from(getWorkAuthOrThrow(workAuth.getWorkAuthId()));
    }

    @Override
    @Transactional
    public WorkAuthResponse updateWorkAuth(Long workAuthId, WorkAuthRequest request) {
        WorkAuthVO stored = getWorkAuthOrThrow(workAuthId);
        WorkHistContext.detail(WorkHistContext.change(
                WorkHistContext.label(stored.getWorkAuthNm(), stored.getWorkAuthCd()),
                WorkHistContext.label(request.workAuthNm(), request.workAuthCd())));
        checkWorkAuthCdNotTaken(request.workAuthCd(), workAuthId);

        WorkAuthVO workAuth = new WorkAuthVO();
        workAuth.setWorkAuthId(workAuthId);
        workAuth.setWorkAuthCd(request.workAuthCd());
        workAuth.setWorkAuthNm(request.workAuthNm());
        workAuth.setWorkAuthDc(request.workAuthDc());
        workAuth.setWorkAuthOrdr(request.workAuthOrdrOrZero());
        workAuth.setUseYn(request.useYnOrDefault());
        workAuthDAO.update(workAuth);

        leaveaTrace("workAuth updated: " + workAuthId);
        return WorkAuthResponse.from(getWorkAuthOrThrow(workAuthId));
    }

    @Override
    @Transactional
    public void deleteWorkAuth(Long workAuthId) {
        WorkAuthVO stored = getWorkAuthOrThrow(workAuthId);
        WorkHistContext.detail(WorkHistContext.label(stored.getWorkAuthNm(), stored.getWorkAuthCd()));

        // 쓰는 사용자가 남아 있는 업무권한을 지우면 사용자의 업무권한이 말없이 사라진다.
        // 사용자를 먼저 다른 업무권한으로 바꾸게 하고, 쓰지 않는 업무권한은 사용여부를 N 으로 두게 한다.
        int userCnt = workAuthDAO.countUsers(workAuthId);
        if (userCnt > 0) {
            throw new BadRequestException(
                    "이 업무권한을 쓰는 사용자가 " + userCnt + "명 있습니다. 먼저 사용자의 업무권한을 바꿔 주세요.");
        }

        workAuthDAO.delete(workAuthId);
        leaveaTrace("workAuth deleted: " + workAuthId);
    }

    private WorkAuthVO getWorkAuthOrThrow(Long workAuthId) {
        return workAuthDAO.selectById(workAuthId)
                .orElseThrow(() -> new NotFoundException("업무권한을 찾을 수 없습니다."));
    }

    /** 업무권한코드는 한 번만 쓸 수 있다. 수정일 때는 자기 자신을 빼고 센다. */
    private void checkWorkAuthCdNotTaken(String workAuthCd, Long exceptWorkAuthId) {
        if (workAuthDAO.countByWorkAuthCd(workAuthCd, exceptWorkAuthId) > 0) {
            throw new DuplicateException("이미 쓰고 있는 업무권한코드입니다.");
        }
    }
}
