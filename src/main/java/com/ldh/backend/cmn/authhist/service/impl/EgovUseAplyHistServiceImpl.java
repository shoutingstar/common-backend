package com.ldh.backend.cmn.authhist.service.impl;

import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.accesshist.dto.AccessHistExcel;
import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;
import com.ldh.backend.cmn.accesshist.util.AccessHistExcelWriter;
import com.ldh.backend.cmn.accesshist.util.PrvcSubject;
import com.ldh.backend.cmn.authhist.dao.UseAplyHistDAO;
import com.ldh.backend.cmn.authhist.dto.UseAplyHistResponse;
import com.ldh.backend.cmn.authhist.dto.UseAplyRsltRequest;
import com.ldh.backend.cmn.authhist.service.EgovUseAplyHistService;
import com.ldh.backend.cmn.authhist.util.AuthHistCode;
import com.ldh.backend.cmn.authhist.util.AuthHistExcelColumns;
import com.ldh.backend.cmn.authhist.vo.UseAplyHistVO;
import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.exception.DuplicateException;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.ntcn.service.EgovNtcnService;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.util.AccountStatusCode;
import com.ldh.backend.cmn.user.vo.UserVO;
import com.ldh.backend.cmn.workhist.util.WorkHistContext;

/** 이용 신청 비즈니스 로직. */
@Service("useAplyHistService")
@Transactional(readOnly = true)
public class EgovUseAplyHistServiceImpl extends EgovAbstractServiceImpl implements EgovUseAplyHistService {

    /** 이용 신청을 처리하는 화면. 알림을 누르면 여기로 간다. */
    private static final String PAGE_URL = "/system/auth-hist";

    private final UseAplyHistDAO useAplyHistDAO;
    private final UserDAO userDAO;
    private final EgovNtcnService ntcnService;

    public EgovUseAplyHistServiceImpl(UseAplyHistDAO useAplyHistDAO, UserDAO userDAO, EgovNtcnService ntcnService) {
        this.useAplyHistDAO = useAplyHistDAO;
        this.userDAO = userDAO;
        this.ntcnService = ntcnService;
    }

    @Override
    @Transactional
    public void insertUseAply(Long userId, String aplyAuthCd, String accessIp) {
        UserVO user = getUserOrThrow(userId);

        UseAplyHistVO hist = new UseAplyHistVO();
        hist.setUserId(user.getUserId());
        hist.setLoginId(user.getLoginId());
        hist.setUserNm(user.getUserNm());
        hist.setDeptNm(user.getDeptNm());
        hist.setChrgWork(user.getChrgWork());
        hist.setAplyIp(accessIp);
        hist.setAplyAuthCd(aplyAuthCd);
        hist.setAplyWorkAuthNm(user.getWorkAuthNm());
        hist.setAprvRsltCd(AuthHistCode.APRV_WAITING);
        useAplyHistDAO.insert(hist);
        // 누가 신청했는지는 적지 않는다. 알림을 읽는 것은 개인정보 접속이력에 남지 않는다.
        ntcnService.insertNtcnForAdmins(userId, "승인을 기다리는 이용 신청이 있습니다.", null, PAGE_URL);
    }

    @Override
    @Transactional
    public UseAplyHistResponse updateAprvRslt(Long adminUserId, Long useAplyHistId, UseAplyRsltRequest request,
            String accessIp) {
        UseAplyHistVO hist = getHistOrThrow(useAplyHistId);
        String target = PrvcSubject.label(hist.getUserNm(), hist.getLoginId());
        boolean approved = AuthHistCode.APRV_APPROVED.equals(request.aprvRsltCd());
        WorkHistContext.target(target);
        WorkHistContext.detail(target + " - " + AuthHistCode.aprvName(request.aprvRsltCd())
                + " (신청 권한: " + AuthHistCode.authLabel(hist.getAplyAuthNm(), hist.getAplyAuthCd(),
                        hist.getAplyWorkAuthNm()) + ")");

        String prcsRsn = request.prcsRsn() == null ? "" : request.prcsRsn().trim();
        if (!approved && prcsRsn.isEmpty()) {
            throw new BadRequestException("반려하려면 처리 사유를 입력하세요.");
        }

        UserVO admin = getUserOrThrow(adminUserId);
        hist.setAprvRsltCd(request.aprvRsltCd());
        hist.setMngrUserId(admin.getUserId());
        hist.setMngrLoginId(admin.getLoginId());
        hist.setMngrNm(admin.getUserNm());
        hist.setPrcsRsn(prcsRsn.isEmpty() ? null : prcsRsn);
        hist.setPrcsIp(accessIp);
        if (useAplyHistDAO.updateAprvRslt(hist) == 0) {
            throw new DuplicateException("이미 처리된 신청입니다.");
        }

        // 신청한 권한은 승인할 때 비로소 붙인다. 그 전에는 일반사용자 권한만 가진 승인대기 계정이다.
        int updated = approved
                ? userDAO.updateApproved(hist.getUserId(), hist.getAplyAuthCd())
                : userDAO.updateRejected(hist.getUserId());
        if (updated == 0) {
            throw new BadRequestException("승인을 기다리는 계정이 아닙니다.");
        }
        leaveaTrace("use application processed: id=" + useAplyHistId + ", result=" + request.aprvRsltCd()
                + ", by=" + adminUserId);
        return UseAplyHistResponse.from(getHistOrThrow(useAplyHistId));
    }

    @Override
    public AccessHistPageResponse<UseAplyHistResponse> selectUseAplyHistList(AccessHistSearchRequest request) {
        request.checkPeriod();
        long totalCount = useAplyHistDAO.countList(request.fromDt(), request.toDt(), request.authCdOrNull(),
                AuthHistCode.aprvRsltCdOrNull(request.rslt()));

        return AccessHistPageResponse.of(selectRows(request, request.offset(), request.sizeOrDefault()),
                request.pageOrFirst(), request.sizeOrDefault(), totalCount);
    }

    @Override
    public AccessHistExcel selectUseAplyHistExcel(AccessHistSearchRequest request) {
        request.checkPeriod();
        AccessHistExcelWriter.checkRowCount(useAplyHistDAO.countList(
                request.fromDt(), request.toDt(), request.authCdOrNull(),
                AuthHistCode.aprvRsltCdOrNull(request.rslt())));

        List<UseAplyHistResponse> rows = selectRows(request, null, null);
        leaveaTrace("use application hist excel: " + rows.size() + " rows");
        return AccessHistExcelWriter.write("이용신청이력", AuthHistExcelColumns.USE_APLY, rows);
    }

    private List<UseAplyHistResponse> selectRows(AccessHistSearchRequest request, Integer offset, Integer limit) {
        return useAplyHistDAO.selectList(request.fromDt(), request.toDt(), request.authCdOrNull(),
                        AuthHistCode.aprvRsltCdOrNull(request.rslt()), offset, limit)
                .stream()
                .map(UseAplyHistResponse::from)
                .toList();
    }

    private UseAplyHistVO getHistOrThrow(Long useAplyHistId) {
        return useAplyHistDAO.selectById(useAplyHistId)
                .orElseThrow(() -> new NotFoundException("이용 신청을 찾을 수 없습니다: " + useAplyHistId));
    }

    private UserVO getUserOrThrow(Long userId) {
        return userDAO.selectById(userId)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다: " + userId));
    }
}
