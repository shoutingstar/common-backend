package com.ldh.backend.cmn.accesshist.service.impl;

import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.accesshist.dao.PrvcAccessHistDAO;
import com.ldh.backend.cmn.accesshist.dto.AccessHistExcel;
import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;
import com.ldh.backend.cmn.accesshist.dto.PrvcAccessHistResponse;
import com.ldh.backend.cmn.accesshist.service.EgovPrvcAccessHistService;
import com.ldh.backend.cmn.accesshist.util.AccessHistCode;
import com.ldh.backend.cmn.accesshist.util.AccessHistExcelColumns;
import com.ldh.backend.cmn.accesshist.util.AccessHistExcelWriter;
import com.ldh.backend.cmn.accesshist.util.PrvcSubject;
import com.ldh.backend.cmn.accesshist.vo.PrvcAccessHistVO;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.menu.service.PageNameResolver;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.vo.UserVO;

/** 개인정보 접속이력 비즈니스 로직. */
@Service("prvcAccessHistService")
@Transactional(readOnly = true)
public class EgovPrvcAccessHistServiceImpl extends EgovAbstractServiceImpl implements EgovPrvcAccessHistService {

    private final PrvcAccessHistDAO prvcAccessHistDAO;
    private final UserDAO userDAO;
    private final PageNameResolver pageNameResolver;

    public EgovPrvcAccessHistServiceImpl(PrvcAccessHistDAO prvcAccessHistDAO, UserDAO userDAO,
            PageNameResolver pageNameResolver) {
        this.prvcAccessHistDAO = prvcAccessHistDAO;
        this.userDAO = userDAO;
        this.pageNameResolver = pageNameResolver;
    }

    @Override
    @Transactional
    public void insertPrvcAccess(Long userId, String pageUrl, Long trgtUserId, PrvcAccessHistVO hist) {
        UserVO user = userDAO.selectById(userId)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다: " + userId));

        if (trgtUserId != null) {
            // 없는 번호로 요청했으면 적을 사람이 없다. 실패 사유로 남는다.
            hist.setTrgtInfo(userDAO.selectById(trgtUserId)
                    .map(trgt -> PrvcSubject.label(trgt.getUserNm(), trgt.getLoginId()))
                    .orElse(null));
        }

        PageNameResolver.PageName name = pageNameResolver.resolve(pageUrl);
        hist.setMenuNm(name.menuNm());
        hist.setPageNm(name.pageNm());
        hist.setUserId(user.getUserId());
        hist.setAuthCd(user.getAuthCd());
        hist.setLoginId(user.getLoginId());
        hist.setUserNm(user.getUserNm());
        hist.setDeptNm(user.getDeptNm());
        hist.setFailRsn(AccessHistCode.cut(hist.getFailRsn(), AccessHistCode.FAIL_RSN_MAX_LENGTH));
        prvcAccessHistDAO.insert(hist);
    }

    @Override
    public AccessHistPageResponse<PrvcAccessHistResponse> selectPrvcAccessHistList(AccessHistSearchRequest request) {
        request.checkPeriod();

        long totalCount = prvcAccessHistDAO.countList(
                request.fromDt(), request.toDt(), request.authCdOrNull(), request.rsltCdOrNull());

        return AccessHistPageResponse.of(selectRows(request, request.offset(), request.sizeOrDefault()),
                request.pageOrFirst(), request.sizeOrDefault(), totalCount);
    }

    @Override
    public AccessHistExcel selectPrvcAccessHistExcel(AccessHistSearchRequest request) {
        request.checkPeriod();
        AccessHistExcelWriter.checkRowCount(prvcAccessHistDAO.countList(
                request.fromDt(), request.toDt(), request.authCdOrNull(), request.rsltCdOrNull()));

        List<PrvcAccessHistResponse> rows = selectRows(request, null, null);
        leaveaTrace("prvc access hist excel: " + rows.size() + " rows");
        return AccessHistExcelWriter.write("개인정보접속이력", AccessHistExcelColumns.PRVC, rows);
    }

    private List<PrvcAccessHistResponse> selectRows(AccessHistSearchRequest request, Integer offset,
            Integer limit) {
        return prvcAccessHistDAO.selectList(request.fromDt(), request.toDt(), request.authCdOrNull(),
                        request.rsltCdOrNull(), offset, limit)
                .stream()
                .map(PrvcAccessHistResponse::from)
                .toList();
    }
}
