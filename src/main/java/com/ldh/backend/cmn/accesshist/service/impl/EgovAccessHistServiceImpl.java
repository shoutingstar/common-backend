package com.ldh.backend.cmn.accesshist.service.impl;

import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.accesshist.dao.AccessHistDAO;
import com.ldh.backend.cmn.accesshist.dto.AccessHistExcel;
import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.accesshist.dto.AccessHistResponse;
import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;
import com.ldh.backend.cmn.accesshist.service.EgovAccessHistService;
import com.ldh.backend.cmn.accesshist.util.AccessHistCode;
import com.ldh.backend.cmn.accesshist.util.AccessHistExcelColumns;
import com.ldh.backend.cmn.accesshist.util.AccessHistExcelWriter;
import com.ldh.backend.cmn.accesshist.vo.AccessHistVO;
import com.ldh.backend.cmn.user.vo.UserVO;

/** 로그인 이력 비즈니스 로직. */
@Service("accessHistService")
@Transactional(readOnly = true)
public class EgovAccessHistServiceImpl extends EgovAbstractServiceImpl implements EgovAccessHistService {

    private final AccessHistDAO accessHistDAO;

    public EgovAccessHistServiceImpl(AccessHistDAO accessHistDAO) {
        this.accessHistDAO = accessHistDAO;
    }

    @Override
    @Transactional
    public void insertLoginSuccess(UserVO user, String accessIp) {
        AccessHistVO hist = new AccessHistVO();
        hist.setUserId(user.getUserId());
        hist.setLoginId(user.getLoginId());
        hist.setUserNm(user.getUserNm());
        hist.setAuthCd(user.getAuthCd());
        hist.setDeptNm(user.getDeptNm());
        hist.setAccessIp(accessIp);
        hist.setLoginRsltCd(AccessHistCode.RSLT_SUCCESS);
        hist.setVrfcStepCd(AccessHistCode.STEP_FIRST);
        accessHistDAO.insert(hist);
    }

    /**
     * 실패는 따로 떼어 낸 트랜잭션에 적는다.
     * 부르는 쪽(로그인)은 바로 뒤에 예외를 던지는데, 같은 트랜잭션이면 이 기록까지 함께 되돌아간다.
     * 그러면 정작 남겨야 할 실패 이력이 하나도 쌓이지 않는다.
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void insertLoginFail(String loginId, UserVO user, String failRsn, String accessIp) {
        AccessHistVO hist = new AccessHistVO();
        hist.setLoginId(loginId);
        hist.setAccessIp(accessIp);
        hist.setLoginRsltCd(AccessHistCode.RSLT_FAIL);
        hist.setVrfcStepCd(AccessHistCode.STEP_FIRST);
        hist.setFailRsn(AccessHistCode.cut(failRsn, AccessHistCode.FAIL_RSN_MAX_LENGTH));
        if (user != null) {
            hist.setUserId(user.getUserId());
            hist.setUserNm(user.getUserNm());
            hist.setAuthCd(user.getAuthCd());
            hist.setDeptNm(user.getDeptNm());
        }
        accessHistDAO.insert(hist);
    }

    @Override
    @Transactional
    public void updateLogoutDt(Long userId) {
        if (userId == null) {
            return;
        }
        accessHistDAO.updateLogoutDt(userId);
    }

    @Override
    public AccessHistPageResponse<AccessHistResponse> selectAccessHistList(AccessHistSearchRequest request) {
        request.checkPeriod();

        long totalCount = accessHistDAO.countList(
                request.fromDt(), request.toDt(), request.authCdOrNull(), request.rsltCdOrNull());

        return AccessHistPageResponse.of(selectRows(request, request.offset(), request.sizeOrDefault()),
                request.pageOrFirst(), request.sizeOrDefault(), totalCount);
    }

    @Override
    public AccessHistExcel selectAccessHistExcel(AccessHistSearchRequest request) {
        request.checkPeriod();
        AccessHistExcelWriter.checkRowCount(accessHistDAO.countList(
                request.fromDt(), request.toDt(), request.authCdOrNull(), request.rsltCdOrNull()));

        // limit 을 null 로 줘서 조건에 맞는 전부를 받는다. 화면에 보이는 쪽만 담지 않는다.
        List<AccessHistResponse> rows = selectRows(request, null, null);
        leaveaTrace("access hist excel: " + rows.size() + " rows");
        return AccessHistExcelWriter.write("로그인이력", AccessHistExcelColumns.LOGIN, rows);
    }

    private List<AccessHistResponse> selectRows(AccessHistSearchRequest request, Integer offset, Integer limit) {
        return accessHistDAO.selectList(request.fromDt(), request.toDt(), request.authCdOrNull(),
                        request.rsltCdOrNull(), offset, limit)
                .stream()
                .map(AccessHistResponse::from)
                .toList();
    }
}
