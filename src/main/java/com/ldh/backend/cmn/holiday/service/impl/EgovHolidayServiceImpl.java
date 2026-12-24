package com.ldh.backend.cmn.holiday.service.impl;

import java.time.LocalDate;
import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.exception.DuplicateException;
import com.ldh.backend.cmn.exception.ForbiddenException;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.holiday.dao.HolidayDAO;
import com.ldh.backend.cmn.holiday.dto.HolidayRequest;
import com.ldh.backend.cmn.holiday.dto.HolidayResponse;
import com.ldh.backend.cmn.holiday.dto.HolidaySyncResponse;
import com.ldh.backend.cmn.holiday.dto.PublicHoliday;
import com.ldh.backend.cmn.holiday.service.EgovHolidayService;
import com.ldh.backend.cmn.holiday.service.PublicHolidayClient;
import com.ldh.backend.cmn.holiday.util.HolidayCode;
import com.ldh.backend.cmn.holiday.vo.HolidayVO;
import com.ldh.backend.cmn.user.service.EgovUserService;
import com.ldh.backend.cmn.workhist.util.WorkHistContext;

/**
 * 공휴일 관리 비즈니스 로직.
 *
 * 관리자 확인을 인터셉터가 아니라 여기서 하는 이유는, 같은 /api/holidays 경로를
 * GET 은 모두가, 쓰기는 관리자만 쓰기 때문이다. 인터셉터는 메서드를 가려내지 못한다.
 */
@Service("holidayService")
@Transactional(readOnly = true)
public class EgovHolidayServiceImpl extends EgovAbstractServiceImpl implements EgovHolidayService {

    /** 오타로 엉뚱한 해를 동기화하지 않도록 범위를 둔다. */
    private static final int MIN_YEAR = 2000;
    private static final int MAX_YEAR = 2100;

    private final HolidayDAO holidayDAO;
    private final EgovUserService userService;
    private final PublicHolidayClient publicHolidayClient;

    public EgovHolidayServiceImpl(HolidayDAO holidayDAO, EgovUserService userService,
            PublicHolidayClient publicHolidayClient) {
        this.holidayDAO = holidayDAO;
        this.userService = userService;
        this.publicHolidayClient = publicHolidayClient;
    }

    @Override
    public List<HolidayResponse> selectHolidays(LocalDate from, LocalDate to) {
        validatePeriod(from, to);
        return holidayDAO.selectByPeriod(from, to).stream().map(HolidayResponse::from).toList();
    }

    @Override
    public List<HolidayResponse> selectHolidaysForManage(Long userId, LocalDate from, LocalDate to) {
        requireAdmin(userId);
        validatePeriod(from, to);
        return holidayDAO.selectAllByPeriod(from, to).stream().map(HolidayResponse::from).toList();
    }

    @Override
    public HolidayResponse selectHoliday(Long hldyId) {
        return HolidayResponse.from(getHolidayOrThrow(hldyId));
    }

    @Override
    @Transactional
    public HolidayResponse insertHoliday(Long userId, HolidayRequest request) {
        WorkHistContext.detail(workDetail(request.hldyDe(), request.hldyNm()));
        requireAdmin(userId);
        String seCode = resolveSeCode(request.hldySeCd());
        requireNoDuplicate(request.hldyDe(), request.hldyNm(), null);

        HolidayVO holiday = new HolidayVO();
        holiday.setHldyDe(request.hldyDe());
        holiday.setHldyNm(request.hldyNm().trim());
        holiday.setHldySeCd(seCode);
        holiday.setHldyDc(request.hldyDc());
        // 화면에서 넣는 휴일이므로 출처는 직접등록이다. 동기화가 이 줄을 건드리지 않는다.
        holiday.setSrcSeCd(HolidayCode.SRC_MANUAL);
        holiday.setUseYn(request.useYnOrDefault());
        holiday.setRegUserId(userId);
        holidayDAO.insert(holiday);

        leaveaTrace("holiday inserted: hldyId=" + holiday.getHldyId());
        return HolidayResponse.from(getHolidayOrThrow(holiday.getHldyId()));
    }

    @Override
    @Transactional
    public HolidayResponse updateHoliday(Long userId, Long hldyId, HolidayRequest request) {
        requireAdmin(userId);
        HolidayVO stored = getHolidayOrThrow(hldyId);
        WorkHistContext.detail(WorkHistContext.change(
                workDetail(stored.getHldyDe(), stored.getHldyNm()),
                workDetail(request.hldyDe(), request.hldyNm())));
        String seCode = resolveSeCode(request.hldySeCd());
        requireNoDuplicate(request.hldyDe(), request.hldyNm(), hldyId);

        HolidayVO holiday = new HolidayVO();
        holiday.setHldyId(hldyId);
        holiday.setHldyDe(request.hldyDe());
        holiday.setHldyNm(request.hldyNm().trim());
        holiday.setHldySeCd(seCode);
        holiday.setHldyDc(request.hldyDc());
        holiday.setUseYn(request.useYnOrDefault());
        holidayDAO.update(holiday);

        leaveaTrace("holiday updated: hldyId=" + hldyId);
        return HolidayResponse.from(getHolidayOrThrow(hldyId));
    }

    @Override
    @Transactional
    public void deleteHoliday(Long userId, Long hldyId) {
        requireAdmin(userId);
        HolidayVO stored = getHolidayOrThrow(hldyId);
        WorkHistContext.detail(workDetail(stored.getHldyDe(), stored.getHldyNm()));
        holidayDAO.delete(hldyId);
        leaveaTrace("holiday deleted: hldyId=" + hldyId);
    }

    @Override
    @Transactional
    public HolidaySyncResponse syncHolidays(Long userId, int year) {
        WorkHistContext.detail(year + "년");
        requireAdmin(userId);
        if (year < MIN_YEAR || year > MAX_YEAR) {
            throw new BadRequestException(MIN_YEAR + "년부터 " + MAX_YEAR + "년 사이로 입력하세요.");
        }

        List<PublicHoliday> fetched = publicHolidayClient.fetch(year);
        int saved = 0;
        for (PublicHoliday publicHoliday : fetched) {
            // 이미 있는 날은 건드리지 않는다. 관리자가 손으로 고쳐 둔 것을 되돌리지 않으려는 것이다.
            if (holidayDAO.countSameDay(publicHoliday.hldyDe(), publicHoliday.hldyNm(), null) > 0) {
                continue;
            }
            HolidayVO holiday = new HolidayVO();
            holiday.setHldyDe(publicHoliday.hldyDe());
            holiday.setHldyNm(publicHoliday.hldyNm());
            holiday.setHldySeCd(seCodeOf(publicHoliday.hldyNm()));
            holiday.setHldyDc(null);
            holiday.setSrcSeCd(HolidayCode.SRC_API);
            holiday.setUseYn("Y");
            holiday.setRegUserId(userId);
            holidayDAO.insert(holiday);
            saved++;
        }

        WorkHistContext.detail(year + "년, " + saved + "건 추가");
        leaveaTrace("holiday synced: year=" + year + ", fetched=" + fetched.size() + ", saved=" + saved);
        return new HolidaySyncResponse(year, fetched.size(), saved);
    }

    @Override
    public boolean isSyncAvailable() {
        return publicHolidayClient.isConfigured();
    }

    /**
     * 공공데이터는 임시공휴일도 함께 내려 준다.
     * 전자정부 공통컴포넌트가 둘을 나눠 두었으니 여기서도 이름으로 갈라 담는다.
     */
    private String seCodeOf(String holidayName) {
        return holidayName.contains("임시공휴일")
                ? HolidayCode.SE_TEMPORARY
                : HolidayCode.SE_STATUTORY;
    }

    /** 휴일구분을 지정하지 않으면 회사지정휴일로 둔다. 화면에서 직접 넣는 대부분이 이것이다. */
    private String resolveSeCode(String seCode) {
        if (!StringUtils.hasText(seCode)) {
            return HolidayCode.SE_COMPANY;
        }
        if (!HolidayCode.isValidSeCode(seCode)) {
            throw new BadRequestException("휴일구분을 다시 선택하세요.");
        }
        return seCode;
    }

    private void requireNoDuplicate(LocalDate hldyDe, String hldyNm, Long exceptId) {
        if (holidayDAO.countSameDay(hldyDe, hldyNm.trim(), exceptId) > 0) {
            throw new DuplicateException("같은 날짜에 같은 이름의 휴일이 이미 있습니다.");
        }
    }

    private void validatePeriod(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new BadRequestException("조회 기간을 입력하세요.");
        }
        if (to.isBefore(from)) {
            throw new BadRequestException("조회 종료일이 시작일보다 빠릅니다.");
        }
    }

    /** 업무 이력에 적을 내용. '2026-12-25 성탄절' */
    private String workDetail(LocalDate hldyDe, String hldyNm) {
        return hldyDe + " " + hldyNm.trim();
    }

    private void requireAdmin(Long userId) {
        if (userId == null || !userService.isAdmin(userId)) {
            throw new ForbiddenException("관리자 권한이 필요합니다.");
        }
    }

    private HolidayVO getHolidayOrThrow(Long hldyId) {
        return holidayDAO.selectById(hldyId)
                .orElseThrow(() -> new NotFoundException("휴일을 찾을 수 없습니다."));
    }
}
