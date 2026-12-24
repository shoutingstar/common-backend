package com.ldh.backend.cmn.accesshist.service.impl;

import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.accesshist.dao.PageAccessHistDAO;
import com.ldh.backend.cmn.accesshist.dto.AccessHistExcel;
import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;
import com.ldh.backend.cmn.accesshist.dto.PageAccessHistResponse;
import com.ldh.backend.cmn.accesshist.service.EgovPageAccessHistService;
import com.ldh.backend.cmn.accesshist.util.AccessHistCode;
import com.ldh.backend.cmn.accesshist.util.AccessHistExcelColumns;
import com.ldh.backend.cmn.accesshist.util.AccessHistExcelWriter;
import com.ldh.backend.cmn.accesshist.vo.PageAccessHistVO;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.menu.service.PageNameResolver;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.service.EgovUserService;
import com.ldh.backend.cmn.user.vo.UserVO;

/** 페이지 접속이력 비즈니스 로직. */
@Service("pageAccessHistService")
@Transactional(readOnly = true)
public class EgovPageAccessHistServiceImpl extends EgovAbstractServiceImpl implements EgovPageAccessHistService {

    /** 이 경로 아래는 관리자 화면이다. 프론트의 AdminRoute 가 감싸는 범위와 같아야 한다. */
    private static final String ADMIN_PAGE_PREFIX = "/system/";

    private final PageAccessHistDAO pageAccessHistDAO;
    private final UserDAO userDAO;
    private final EgovUserService userService;
    private final PageNameResolver pageNameResolver;

    public EgovPageAccessHistServiceImpl(PageAccessHistDAO pageAccessHistDAO, UserDAO userDAO,
            EgovUserService userService, PageNameResolver pageNameResolver) {
        this.pageAccessHistDAO = pageAccessHistDAO;
        this.userDAO = userDAO;
        this.userService = userService;
        this.pageNameResolver = pageNameResolver;
    }

    @Override
    @Transactional
    public void insertPageAccess(Long userId, String pageUrl, String accessIp) {
        UserVO user = userDAO.selectById(userId)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다: " + userId));

        PageAccessHistVO hist = new PageAccessHistVO();
        hist.setPageUrl(pageUrl);
        PageNameResolver.PageName name = pageNameResolver.resolve(pageUrl);
        hist.setMenuNm(name.menuNm());
        hist.setPageNm(name.pageNm());
        hist.setUserId(user.getUserId());
        hist.setAuthCd(user.getAuthCd());
        hist.setLoginId(user.getLoginId());
        hist.setUserNm(user.getUserNm());
        hist.setDeptNm(user.getDeptNm());
        hist.setAccessIp(accessIp);

        // 라우터는 대소문자를 가리지 않으므로 여기서도 가리지 않는다.
        boolean adminPage = pageUrl.toLowerCase().startsWith(ADMIN_PAGE_PREFIX);
        if (adminPage && !userService.isAdmin(userId)) {
            hist.setAccessRsltCd(AccessHistCode.RSLT_FAIL);
            hist.setFailRsn(AccessHistCode.FAIL_NO_PERMISSION);
        } else {
            hist.setAccessRsltCd(AccessHistCode.RSLT_SUCCESS);
        }
        pageAccessHistDAO.insert(hist);
    }

    @Override
    public AccessHistPageResponse<PageAccessHistResponse> selectPageAccessHistList(AccessHistSearchRequest request) {
        request.checkPeriod();

        long totalCount = pageAccessHistDAO.countList(
                request.fromDt(), request.toDt(), request.authCdOrNull(), request.rsltCdOrNull());

        return AccessHistPageResponse.of(selectRows(request, request.offset(), request.sizeOrDefault()),
                request.pageOrFirst(), request.sizeOrDefault(), totalCount);
    }

    @Override
    public AccessHistExcel selectPageAccessHistExcel(AccessHistSearchRequest request) {
        request.checkPeriod();
        AccessHistExcelWriter.checkRowCount(pageAccessHistDAO.countList(
                request.fromDt(), request.toDt(), request.authCdOrNull(), request.rsltCdOrNull()));

        List<PageAccessHistResponse> rows = selectRows(request, null, null);
        leaveaTrace("page access hist excel: " + rows.size() + " rows");
        return AccessHistExcelWriter.write("페이지접속이력", AccessHistExcelColumns.PAGE, rows);
    }

    private List<PageAccessHistResponse> selectRows(AccessHistSearchRequest request, Integer offset,
            Integer limit) {
        return pageAccessHistDAO.selectList(request.fromDt(), request.toDt(), request.authCdOrNull(),
                        request.rsltCdOrNull(), offset, limit)
                .stream()
                .map(PageAccessHistResponse::from)
                .toList();
    }
}
