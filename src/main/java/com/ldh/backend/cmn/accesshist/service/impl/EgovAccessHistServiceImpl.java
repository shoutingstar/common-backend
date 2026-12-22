package com.ldh.backend.cmn.accesshist.service.impl;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.accesshist.dao.AccessHistDAO;
import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.accesshist.dto.AccessHistResponse;
import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;
import com.ldh.backend.cmn.accesshist.service.EgovAccessHistService;
import com.ldh.backend.cmn.accesshist.util.AccessHistCode;
import com.ldh.backend.cmn.accesshist.util.AccessHistExcelWriter;
import com.ldh.backend.cmn.accesshist.vo.AccessHistVO;
import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.user.vo.UserVO;

/** 사용자 접속 이력 비즈니스 로직. */
@Service("accessHistService")
@Transactional(readOnly = true)
public class EgovAccessHistServiceImpl extends EgovAbstractServiceImpl implements EgovAccessHistService {

    /**
     * 엑셀 한 번에 담을 수 있는 최대 건수.
     * 넘으면 조용히 자르지 않고 기간을 좁혀 달라고 알린다. 잘린 줄 모르는 쪽이 더 위험하다.
     */
    private static final int EXCEL_MAX_ROWS = 100_000;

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
        hist.setFailRsn(cut(failRsn));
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
    public AccessHistPageResponse selectAccessHistList(AccessHistSearchRequest request) {
        checkPeriod(request);

        OffsetDateTime fromDt = startOfDay(request.fromDe());
        OffsetDateTime toDt = endOfDay(request.toDe());
        String authCd = request.authCdOrNull();
        String rsltCd = request.loginRsltCdOrNull();

        long totalCount = accessHistDAO.countList(fromDt, toDt, authCd, rsltCd);

        int page = request.pageOrFirst();
        int size = request.sizeOrDefault();
        List<AccessHistResponse> content = accessHistDAO
                .selectList(fromDt, toDt, authCd, rsltCd, (page - 1) * size, size)
                .stream()
                .map(AccessHistResponse::from)
                .toList();

        return AccessHistPageResponse.of(content, page, size, totalCount);
    }

    @Override
    public byte[] selectAccessHistExcel(AccessHistSearchRequest request) {
        checkPeriod(request);

        OffsetDateTime fromDt = startOfDay(request.fromDe());
        OffsetDateTime toDt = endOfDay(request.toDe());
        String authCd = request.authCdOrNull();
        String rsltCd = request.loginRsltCdOrNull();

        long totalCount = accessHistDAO.countList(fromDt, toDt, authCd, rsltCd);
        if (totalCount > EXCEL_MAX_ROWS) {
            throw new BadRequestException(
                    "내려받을 건수가 너무 많습니다 (" + totalCount + "건). 기간을 좁혀 주세요. "
                            + "한 번에 " + EXCEL_MAX_ROWS + "건까지 받을 수 있습니다.");
        }

        // limit 을 null 로 줘서 조건에 맞는 전부를 받는다. 화면에 보이는 쪽만 담지 않는다.
        List<AccessHistResponse> rows = accessHistDAO
                .selectList(fromDt, toDt, authCd, rsltCd, null, null)
                .stream()
                .map(AccessHistResponse::from)
                .toList();

        leaveaTrace("access hist excel: " + rows.size() + " rows");
        return AccessHistExcelWriter.write(rows);
    }

    /** 시작일이 종료일보다 뒤면 조회해 봐야 0 건이다. 미리 알려 준다. */
    private void checkPeriod(AccessHistSearchRequest request) {
        if (request.fromDe() != null && request.toDe() != null
                && request.fromDe().isAfter(request.toDe())) {
            throw new BadRequestException("시작일이 종료일보다 뒤입니다.");
        }
    }

    /** 그 날 00:00:00 부터. 날짜를 안 주면 아래쪽 경계를 두지 않는다. */
    private OffsetDateTime startOfDay(LocalDate date) {
        return date == null ? null : date.atStartOfDay(ZoneId.systemDefault()).toOffsetDateTime();
    }

    /** 그 날 23:59:59.999999999 까지. 종료일 당일 기록이 빠지지 않게 하려는 것이다. */
    private OffsetDateTime endOfDay(LocalDate date) {
        return date == null ? null : date.atTime(LocalTime.MAX).atZone(ZoneId.systemDefault())
                .toOffsetDateTime();
    }

    /** 실패사유가 컬럼 길이를 넘으면 자른다. 기록 때문에 로그인 처리가 깨지면 안 된다. */
    private String cut(String failRsn) {
        if (failRsn == null) {
            return null;
        }
        return failRsn.length() <= AccessHistCode.FAIL_RSN_MAX_LENGTH
                ? failRsn
                : failRsn.substring(0, AccessHistCode.FAIL_RSN_MAX_LENGTH);
    }
}
