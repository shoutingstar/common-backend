package com.ldh.backend.cmn.workhist.service.impl;

import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.accesshist.dto.AccessHistExcel;
import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;
import com.ldh.backend.cmn.accesshist.util.AccessHistCode;
import com.ldh.backend.cmn.accesshist.util.AccessHistExcelWriter;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.menu.service.PageNameResolver;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.vo.UserVO;
import com.ldh.backend.cmn.workhist.dao.AdminWorkHistDAO;
import com.ldh.backend.cmn.workhist.dao.UserWorkHistDAO;
import com.ldh.backend.cmn.workhist.dto.AdminWorkHistResponse;
import com.ldh.backend.cmn.workhist.dto.UserWorkHistResponse;
import com.ldh.backend.cmn.workhist.dto.WorkHistRecord;
import com.ldh.backend.cmn.workhist.service.EgovWorkHistService;
import com.ldh.backend.cmn.workhist.util.WorkHistCode;
import com.ldh.backend.cmn.workhist.util.WorkHistExcelColumns;
import com.ldh.backend.cmn.workhist.vo.AdminWorkHistVO;
import com.ldh.backend.cmn.workhist.vo.UserWorkHistVO;
import com.ldh.backend.cmn.workhist.vo.WorkHistVO;

/** 사용자 활동(업무) 이력 비즈니스 로직. */
@Service("workHistService")
@Transactional(readOnly = true)
public class EgovWorkHistServiceImpl extends EgovAbstractServiceImpl implements EgovWorkHistService {

    private final UserWorkHistDAO userWorkHistDAO;
    private final AdminWorkHistDAO adminWorkHistDAO;
    private final UserDAO userDAO;
    private final PageNameResolver pageNameResolver;

    public EgovWorkHistServiceImpl(UserWorkHistDAO userWorkHistDAO, AdminWorkHistDAO adminWorkHistDAO,
            UserDAO userDAO, PageNameResolver pageNameResolver) {
        this.userWorkHistDAO = userWorkHistDAO;
        this.adminWorkHistDAO = adminWorkHistDAO;
        this.userDAO = userDAO;
        this.pageNameResolver = pageNameResolver;
    }

    @Override
    @Transactional
    public void insertWork(Long userId, WorkHistRecord work) {
        if (WorkHistCode.isAdminPage(work.pageUrl())) {
            AdminWorkHistVO hist = new AdminWorkHistVO();
            fill(hist, userId, work);
            hist.setTrgtInfo(work.trgtInfo());
            hist.setPrcsRsltCd(work.success() ? AccessHistCode.RSLT_SUCCESS : AccessHistCode.RSLT_FAIL);
            hist.setFailRsn(AccessHistCode.cut(work.failRsn(), AccessHistCode.FAIL_RSN_MAX_LENGTH));
            adminWorkHistDAO.insert(hist);
        } else if (work.success()) {
            UserWorkHistVO hist = new UserWorkHistVO();
            fill(hist, userId, work);
            userWorkHistDAO.insert(hist);
        }
    }

    private void fill(WorkHistVO hist, Long userId, WorkHistRecord work) {
        UserVO user = userDAO.selectById(userId)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다: " + userId));
        PageNameResolver.PageName name = pageNameResolver.resolve(work.pageUrl());

        hist.setMenuNm(name.menuNm());
        hist.setPageNm(name.pageNm());
        hist.setInfoSeCd(work.infoSeCd());
        hist.setWorkTypeCd(work.workTypeCd());
        hist.setWorkCn(AccessHistCode.cut(work.workCn(), WorkHistCode.WORK_CN_MAX_LENGTH));
        hist.setUserId(user.getUserId());
        hist.setAuthCd(user.getAuthCd());
        hist.setLoginId(user.getLoginId());
        hist.setUserNm(user.getUserNm());
        hist.setDeptNm(user.getDeptNm());
        hist.setAccessIp(work.accessIp());
    }

    @Override
    public AccessHistPageResponse<UserWorkHistResponse> selectUserWorkHistList(AccessHistSearchRequest request) {
        request.checkPeriod();
        long totalCount = userWorkHistDAO.countList(request.fromDt(), request.toDt(), request.authCdOrNull());

        return AccessHistPageResponse.of(selectUserRows(request, request.offset(), request.sizeOrDefault()),
                request.pageOrFirst(), request.sizeOrDefault(), totalCount);
    }

    @Override
    public AccessHistExcel selectUserWorkHistExcel(AccessHistSearchRequest request) {
        request.checkPeriod();
        AccessHistExcelWriter.checkRowCount(
                userWorkHistDAO.countList(request.fromDt(), request.toDt(), request.authCdOrNull()));

        List<UserWorkHistResponse> rows = selectUserRows(request, null, null);
        leaveaTrace("user work hist excel: " + rows.size() + " rows");
        return AccessHistExcelWriter.write("사용자업무이력", WorkHistExcelColumns.USER, rows);
    }

    private List<UserWorkHistResponse> selectUserRows(AccessHistSearchRequest request, Integer offset,
            Integer limit) {
        return userWorkHistDAO.selectList(request.fromDt(), request.toDt(), request.authCdOrNull(), offset, limit)
                .stream()
                .map(UserWorkHistResponse::from)
                .toList();
    }

    @Override
    public AccessHistPageResponse<AdminWorkHistResponse> selectAdminWorkHistList(AccessHistSearchRequest request) {
        request.checkPeriod();
        long totalCount = adminWorkHistDAO.countList(request.fromDt(), request.toDt(), request.rsltCdOrNull());

        return AccessHistPageResponse.of(selectAdminRows(request, request.offset(), request.sizeOrDefault()),
                request.pageOrFirst(), request.sizeOrDefault(), totalCount);
    }

    @Override
    public AccessHistExcel selectAdminWorkHistExcel(AccessHistSearchRequest request) {
        request.checkPeriod();
        AccessHistExcelWriter.checkRowCount(
                adminWorkHistDAO.countList(request.fromDt(), request.toDt(), request.rsltCdOrNull()));

        List<AdminWorkHistResponse> rows = selectAdminRows(request, null, null);
        leaveaTrace("admin work hist excel: " + rows.size() + " rows");
        return AccessHistExcelWriter.write("관리자업무이력", WorkHistExcelColumns.ADMIN, rows);
    }

    private List<AdminWorkHistResponse> selectAdminRows(AccessHistSearchRequest request, Integer offset,
            Integer limit) {
        return adminWorkHistDAO.selectList(request.fromDt(), request.toDt(), request.rsltCdOrNull(), offset, limit)
                .stream()
                .map(AdminWorkHistResponse::from)
                .toList();
    }
}
