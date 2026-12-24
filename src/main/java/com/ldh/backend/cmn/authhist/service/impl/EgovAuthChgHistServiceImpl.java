package com.ldh.backend.cmn.authhist.service.impl;

import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.accesshist.dto.AccessHistExcel;
import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;
import com.ldh.backend.cmn.accesshist.util.AccessHistExcelWriter;
import com.ldh.backend.cmn.authhist.dao.AuthChgHistDAO;
import com.ldh.backend.cmn.authhist.dto.AuthChgHistResponse;
import com.ldh.backend.cmn.authhist.service.EgovAuthChgHistService;
import com.ldh.backend.cmn.authhist.util.AuthHistExcelColumns;
import com.ldh.backend.cmn.authhist.vo.AuthChgHistVO;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.vo.UserVO;

/** 권한변경이력 비즈니스 로직. */
@Service("authChgHistService")
@Transactional(readOnly = true)
public class EgovAuthChgHistServiceImpl extends EgovAbstractServiceImpl implements EgovAuthChgHistService {

    private final AuthChgHistDAO authChgHistDAO;
    private final UserDAO userDAO;

    public EgovAuthChgHistServiceImpl(AuthChgHistDAO authChgHistDAO, UserDAO userDAO) {
        this.authChgHistDAO = authChgHistDAO;
        this.userDAO = userDAO;
    }

    @Override
    @Transactional
    public void insertAuthChg(Long adminUserId, UserVO before, UserVO after, String prcsRsn, String accessIp) {
        UserVO admin = userDAO.selectById(adminUserId)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다: " + adminUserId));

        AuthChgHistVO hist = new AuthChgHistVO();
        hist.setBfrAuthCd(before.getAuthCd());
        hist.setBfrWorkAuthNm(before.getWorkAuthNm());
        hist.setAftAuthCd(after.getAuthCd());
        hist.setAftWorkAuthNm(after.getWorkAuthNm());
        hist.setUserId(after.getUserId());
        hist.setLoginId(after.getLoginId());
        hist.setUserNm(after.getUserNm());
        hist.setDeptNm(after.getDeptNm());
        hist.setChrgWork(after.getChrgWork());
        hist.setMngrUserId(admin.getUserId());
        hist.setMngrLoginId(admin.getLoginId());
        hist.setMngrNm(admin.getUserNm());
        hist.setPrcsRsn(prcsRsn);
        hist.setPrcsIp(accessIp);
        authChgHistDAO.insert(hist);
    }

    @Override
    public AccessHistPageResponse<AuthChgHistResponse> selectAuthChgHistList(AccessHistSearchRequest request) {
        request.checkPeriod();
        long totalCount = authChgHistDAO.countList(request.fromDt(), request.toDt(), request.authCdOrNull());

        return AccessHistPageResponse.of(selectRows(request, request.offset(), request.sizeOrDefault()),
                request.pageOrFirst(), request.sizeOrDefault(), totalCount);
    }

    @Override
    public AccessHistExcel selectAuthChgHistExcel(AccessHistSearchRequest request) {
        request.checkPeriod();
        AccessHistExcelWriter.checkRowCount(authChgHistDAO.countList(
                request.fromDt(), request.toDt(), request.authCdOrNull()));

        List<AuthChgHistResponse> rows = selectRows(request, null, null);
        leaveaTrace("authority change hist excel: " + rows.size() + " rows");
        return AccessHistExcelWriter.write("권한변경이력", AuthHistExcelColumns.AUTH_CHG, rows);
    }

    private List<AuthChgHistResponse> selectRows(AccessHistSearchRequest request, Integer offset, Integer limit) {
        return authChgHistDAO.selectList(request.fromDt(), request.toDt(), request.authCdOrNull(),
                        offset, limit)
                .stream()
                .map(AuthChgHistResponse::from)
                .toList();
    }
}
