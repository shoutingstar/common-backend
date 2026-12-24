package com.ldh.backend.cmn.schedule.service.impl;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.exception.ForbiddenException;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.schedule.dao.ScheduleDAO;
import com.ldh.backend.cmn.schedule.dto.ScheduleRequest;
import com.ldh.backend.cmn.schedule.dto.ScheduleResponse;
import com.ldh.backend.cmn.schedule.service.EgovScheduleService;
import com.ldh.backend.cmn.schedule.util.ScheduleCode;
import com.ldh.backend.cmn.schedule.vo.ScheduleVO;
import com.ldh.backend.cmn.user.service.EgovUserService;
import com.ldh.backend.cmn.workhist.util.WorkHistContext;

/**
 * 일정 관리 비즈니스 로직.
 *
 * 누구 일정을 다루는지는 경로나 본문이 아니라 토큰에서 꺼낸 사용자 번호로만 정한다.
 * 마이페이지와 같은 원칙이다. 남의 일정에 닿을 수 있는 길을 만들지 않으려는 것이다.
 */
@Service("scheduleService")
@Transactional(readOnly = true)
public class EgovScheduleServiceImpl extends EgovAbstractServiceImpl implements EgovScheduleService {

    /** 한 번에 조회할 수 있는 기간. 달력은 한 달치만 보면 되므로 넉넉히 1 년으로 둔다. */
    private static final long MAX_PERIOD_DAYS = 366;

    private final ScheduleDAO scheduleDAO;
    private final EgovUserService userService;

    public EgovScheduleServiceImpl(ScheduleDAO scheduleDAO, EgovUserService userService) {
        this.scheduleDAO = scheduleDAO;
        this.userService = userService;
    }

    @Override
    public List<ScheduleResponse> selectSchedules(Long userId, LocalDate from, LocalDate to) {
        validatePeriod(from, to);
        boolean admin = userService.isAdmin(userId);
        return scheduleDAO.selectByPeriod(userId, from, to).stream()
                .map(schedule -> ScheduleResponse.from(schedule, userId, admin))
                .toList();
    }

    @Override
    public ScheduleResponse selectSchedule(Long userId, Long schdlId) {
        ScheduleVO schedule = getVisibleScheduleOrThrow(userId, schdlId);
        return ScheduleResponse.from(schedule, userId, userService.isAdmin(userId));
    }

    @Override
    @Transactional
    public ScheduleResponse insertSchedule(Long userId, ScheduleRequest request) {
        String seCode = resolveSeCode(userId, request.schdlSeCd());
        validateDates(request);

        ScheduleVO schedule = new ScheduleVO();
        schedule.setUserId(userId);
        apply(schedule, request, seCode);
        scheduleDAO.insert(schedule);
        WorkHistContext.detail(workDetail(schedule));

        leaveaTrace("schedule inserted: schdlId=" + schedule.getSchdlId());
        return selectSchedule(userId, schedule.getSchdlId());
    }

    @Override
    @Transactional
    public ScheduleResponse updateSchedule(Long userId, Long schdlId, ScheduleRequest request) {
        ScheduleVO stored = getVisibleScheduleOrThrow(userId, schdlId);
        requireEditable(userId, stored);
        String seCode = resolveSeCode(userId, request.schdlSeCd());
        validateDates(request);

        ScheduleVO schedule = new ScheduleVO();
        schedule.setSchdlId(schdlId);
        apply(schedule, request, seCode);
        scheduleDAO.update(schedule);
        WorkHistContext.detail(workDetail(schedule));

        leaveaTrace("schedule updated: schdlId=" + schdlId);
        return selectSchedule(userId, schdlId);
    }

    @Override
    @Transactional
    public void deleteSchedule(Long userId, Long schdlId) {
        ScheduleVO stored = getVisibleScheduleOrThrow(userId, schdlId);
        requireEditable(userId, stored);
        scheduleDAO.delete(schdlId);
        WorkHistContext.detail(workDetail(stored));
        leaveaTrace("schedule deleted: schdlId=" + schdlId);
    }

    /** 업무 이력에 적을 내용. 개인일정은 관리자에게도 보이지 않으므로 제목과 날짜를 적지 않는다. */
    private String workDetail(ScheduleVO schedule) {
        String seName = ScheduleCode.seName(schedule.getSchdlSeCd());
        if (!ScheduleCode.SE_COMPANY.equals(schedule.getSchdlSeCd())) {
            return seName;
        }
        String period = schedule.getBgnDe().equals(schedule.getEndDe())
                ? schedule.getBgnDe().toString()
                : schedule.getBgnDe() + " ~ " + schedule.getEndDe();
        return seName + " - " + schedule.getSchdlNm() + " (" + period + ")";
    }

    private void apply(ScheduleVO schedule, ScheduleRequest request, String seCode) {
        schedule.setSchdlSeCd(seCode);
        schedule.setSchdlNm(request.schdlNm().trim());
        schedule.setSchdlCn(blankToNull(request.schdlCn()));
        schedule.setSchdlPlace(blankToNull(request.schdlPlace()));
        schedule.setBgnDe(request.bgnDe());
        schedule.setEndDe(request.endDe());
        // 종일 일정에는 시각을 남기지 않는다. 남겨 두면 종일인데 시간이 보이는 꼴이 된다.
        schedule.setBgnTm(request.isAllDay() ? null : request.bgnTm());
        schedule.setEndTm(request.isAllDay() ? null : request.endTm());
        schedule.setAldayYn(request.isAllDay() ? "Y" : "N");
        schedule.setUseYn(request.useYnOrDefault());
    }

    /** 전사공용일정은 관리자만 만들 수 있다. 지정하지 않으면 개인일정으로 둔다. */
    private String resolveSeCode(Long userId, String seCode) {
        if (!StringUtils.hasText(seCode)) {
            return ScheduleCode.SE_PERSONAL;
        }
        if (!ScheduleCode.isValidSeCode(seCode)) {
            throw new BadRequestException("일정구분을 다시 선택하세요.");
        }
        if (ScheduleCode.SE_COMPANY.equals(seCode) && !userService.isAdmin(userId)) {
            throw new ForbiddenException("전사공용일정은 관리자만 등록할 수 있습니다.");
        }
        return seCode;
    }

    private void validateDates(ScheduleRequest request) {
        if (request.endDe().isBefore(request.bgnDe())) {
            throw new BadRequestException("종료일자가 시작일자보다 빠릅니다.");
        }
        if (request.isAllDay()) {
            return;
        }
        if (!StringUtils.hasText(request.bgnTm()) || !StringUtils.hasText(request.endTm())) {
            throw new BadRequestException("시작시각과 종료시각을 입력하세요. 하루 종일이면 종일을 선택하세요.");
        }
        // 하루짜리 일정일 때만 시각 앞뒤를 따진다. 여러 날에 걸친 일정은 끝나는 시각이 더 이를 수 있다.
        if (request.bgnDe().equals(request.endDe())
                && request.endTm().compareTo(request.bgnTm()) < 0) {
            throw new BadRequestException("종료시각이 시작시각보다 빠릅니다.");
        }
    }

    private void validatePeriod(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new BadRequestException("조회 기간을 입력하세요.");
        }
        if (to.isBefore(from)) {
            throw new BadRequestException("조회 종료일이 시작일보다 빠릅니다.");
        }
        if (ChronoUnit.DAYS.between(from, to) > MAX_PERIOD_DAYS) {
            throw new BadRequestException("한 번에 1 년치까지 조회할 수 있습니다.");
        }
    }

    /**
     * 볼 수 있는 일정만 꺼낸다.
     * 남의 개인일정은 403 이 아니라 404 로 막는다.
     * 403 을 주면 그 번호의 일정이 있다는 사실까지 알려 주는 셈이기 때문이다.
     */
    private ScheduleVO getVisibleScheduleOrThrow(Long userId, Long schdlId) {
        ScheduleVO schedule = scheduleDAO.selectById(schdlId)
                .orElseThrow(() -> new NotFoundException("일정을 찾을 수 없습니다."));
        boolean company = ScheduleCode.SE_COMPANY.equals(schedule.getSchdlSeCd());
        boolean mine = schedule.getUserId() != null && schedule.getUserId().equals(userId);
        if (!company && !mine) {
            throw new NotFoundException("일정을 찾을 수 없습니다.");
        }
        return schedule;
    }

    private void requireEditable(Long userId, ScheduleVO schedule) {
        if (ScheduleCode.SE_COMPANY.equals(schedule.getSchdlSeCd())) {
            if (!userService.isAdmin(userId)) {
                throw new ForbiddenException("전사공용일정은 관리자만 고칠 수 있습니다.");
            }
            return;
        }
        if (schedule.getUserId() == null || !schedule.getUserId().equals(userId)) {
            throw new ForbiddenException("내가 올린 일정만 고칠 수 있습니다.");
        }
    }

    /** 빈 문자열은 NULL 로 둔다. 안 적은 것과 빈칸을 적은 것을 같게 보려는 것이다. */
    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
