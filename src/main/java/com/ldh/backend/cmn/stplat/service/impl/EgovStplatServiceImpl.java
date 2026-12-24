package com.ldh.backend.cmn.stplat.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;
import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.exception.DuplicateException;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.stplat.dao.StplatAgreDAO;
import com.ldh.backend.cmn.stplat.dao.StplatDAO;
import com.ldh.backend.cmn.stplat.dto.StplatAgreResponse;
import com.ldh.backend.cmn.stplat.dto.StplatAgreSearchRequest;
import com.ldh.backend.cmn.stplat.dto.StplatContentResponse;
import com.ldh.backend.cmn.stplat.dto.StplatRequest;
import com.ldh.backend.cmn.stplat.dto.StplatResponse;
import com.ldh.backend.cmn.stplat.service.EgovStplatService;
import com.ldh.backend.cmn.stplat.util.StplatStatus;
import com.ldh.backend.cmn.stplat.vo.StplatAgreVO;
import com.ldh.backend.cmn.stplat.vo.StplatVO;
import com.ldh.backend.cmn.user.dto.UserResponse;
import com.ldh.backend.cmn.user.service.EgovUserService;
import com.ldh.backend.cmn.util.LikePattern;
import com.ldh.backend.cmn.workhist.util.WorkHistContext;

/** 약관과 동의 기록 비즈니스 로직. */
@Service("stplatService")
@Transactional(readOnly = true)
public class EgovStplatServiceImpl extends EgovAbstractServiceImpl implements EgovStplatService {

    private final StplatDAO stplatDAO;
    private final StplatAgreDAO stplatAgreDAO;
    private final EgovUserService userService;

    public EgovStplatServiceImpl(StplatDAO stplatDAO, StplatAgreDAO stplatAgreDAO, EgovUserService userService) {
        this.stplatDAO = stplatDAO;
        this.stplatAgreDAO = stplatAgreDAO;
        this.userService = userService;
    }

    @Override
    public List<StplatResponse> selectStplatList() {
        LocalDate today = LocalDate.now();
        List<StplatResponse> rows = new ArrayList<>();
        // 같은 약관끼리 모여 있고 새 버전이 먼저 온다. 그래서 시행일이 된 첫 줄이 시행 중인 버전이다.
        Long group = null;
        boolean currentFound = false;
        for (StplatVO vo : stplatDAO.selectList()) {
            boolean latest = !vo.getFrstStplatId().equals(group);
            if (latest) {
                group = vo.getFrstStplatId();
                currentFound = false;
            }
            boolean scheduled = isScheduled(vo, today);
            StplatStatus status;
            if (!"Y".equals(vo.getUseYn())) {
                status = StplatStatus.OFF;
            } else if (scheduled) {
                status = StplatStatus.SCHEDULED;
            } else {
                status = currentFound ? StplatStatus.PAST : StplatStatus.CURRENT;
                currentFound = true;
            }
            rows.add(StplatResponse.of(vo, status, scheduled, latest));
        }
        return rows;
    }

    @Override
    public StplatContentResponse selectStplat(Long stplatId) {
        return StplatContentResponse.from(getStplatOrThrow(stplatId));
    }

    @Override
    @Transactional
    public StplatContentResponse insertStplat(StplatRequest request) {
        StplatVO stplat = new StplatVO();
        fill(stplat, request);
        stplat.setVerNo(1);
        stplat.setUseYn("Y");
        boolean waiting = false;

        if (request.frstStplatId() != null) {
            List<StplatVO> versions = stplatDAO.selectVersionsForUpdate(request.frstStplatId());
            StplatVO last = versions.stream().findFirst()
                    .filter(v -> v.getFrstStplatId().equals(request.frstStplatId()))
                    .orElseThrow(EgovStplatServiceImpl::notFound);
            stplat.setFrstStplatId(request.frstStplatId());
            stplat.setVerNo(last.getVerNo() + 1);
            stplat.setUseYn(last.getUseYn());
            waiting = isScheduled(last, LocalDate.now());
        }
        WorkHistContext.detail(label(stplat));
        if (waiting) {
            throw new BadRequestException("아직 시행하지 않은 버전이 있습니다. 그 버전을 고치거나 지우세요.");
        }
        check(stplat);
        stplatDAO.insert(stplat);
        leaveaTrace("stplat inserted: " + stplat.getStplatId());
        return StplatContentResponse.from(stplat);
    }

    @Override
    @Transactional
    public void updateStplat(Long stplatId, StplatRequest request) {
        StplatVO stplat = lockScheduled(stplatId, "시행 중이거나 지난 버전은 고칠 수 없습니다. 새 버전을 등록하세요.");
        fill(stplat, request);
        check(stplat);
        stplatDAO.update(stplat);
        leaveaTrace("stplat updated: " + stplatId);
    }

    @Override
    @Transactional
    public void deleteStplat(Long stplatId) {
        lockScheduled(stplatId, "시행 중이거나 지난 버전은 지울 수 없습니다. 쓰지 않으려면 사용을 중지하세요.");
        stplatDAO.delete(stplatId);
        leaveaTrace("stplat deleted: " + stplatId);
    }

    @Override
    @Transactional
    public void updateUseYn(Long stplatId, String useYn) {
        StplatVO stplat = getStplatOrThrow(stplatId);
        WorkHistContext.detail(stplat.getStplatNm() + " - " + ("Y".equals(useYn) ? "사용" : "사용 중지"));
        stplatDAO.updateUseYn(stplat.getFrstStplatId(), useYn);
        leaveaTrace("stplat use changed: " + stplat.getFrstStplatId() + " -> " + useYn);
    }

    @Override
    public List<StplatContentResponse> selectCurrentList() {
        return toContents(stplatDAO.selectCurrent(LocalDate.now()));
    }

    @Override
    public List<StplatContentResponse> selectPendingList(Long userId) {
        return toContents(pendingOf(userId));
    }

    @Override
    @Transactional
    public void insertSignupAgre(Long userId, Collection<Long> agreedStplatIds, String agreIp) {
        insertAgre(userId, stplatDAO.selectCurrent(LocalDate.now()), agreedStplatIds, agreIp);
    }

    @Override
    @Transactional
    public void insertPendingAgre(Long userId, Collection<Long> agreedStplatIds, String agreIp) {
        List<StplatVO> pending = pendingOf(userId);
        WorkHistContext.detail(pending.stream().map(EgovStplatServiceImpl::label).collect(Collectors.joining(", ")));
        insertAgre(userId, pending, agreedStplatIds, agreIp);
    }

    @Override
    public AccessHistPageResponse<StplatAgreResponse> selectAgreList(StplatAgreSearchRequest request) {
        AccessHistSearchRequest period = request.period();
        period.checkPeriod();
        String pattern = LikePattern.containsOrNull(request.keyword());
        List<StplatAgreResponse> content = stplatAgreDAO.selectList(period.fromDt(), period.toDt(),
                request.frstStplatId(), pattern, period.offset(), period.sizeOrDefault()).stream()
                .map(StplatAgreResponse::from).toList();
        return AccessHistPageResponse.of(content, period.pageOrFirst(), period.sizeOrDefault(),
                stplatAgreDAO.countList(period.fromDt(), period.toDt(), request.frstStplatId(), pattern));
    }

    /**
     * 아직 대답하지 않은 시행 중 약관. 필수 약관은 동의할 때까지, 선택 약관은 한 번만 묻는다.
     * 선택 약관만 남았으면 이용을 막지 않는다.
     */
    private List<StplatVO> pendingOf(Long userId) {
        Map<Long, String> answers = stplatAgreDAO.selectAnswers(userId).stream()
                .collect(Collectors.toMap(StplatAgreVO::getStplatId, StplatAgreVO::getAgreYn));
        List<StplatVO> pending = stplatDAO.selectCurrent(LocalDate.now()).stream()
                .filter(s -> isEsntl(s) ? !"Y".equals(answers.get(s.getStplatId()))
                        : !answers.containsKey(s.getStplatId()))
                .toList();
        return pending.stream().anyMatch(EgovStplatServiceImpl::isEsntl) ? pending : List.of();
    }

    /** 물은 약관마다 동의했는지를 한 줄씩 남긴다. 묻지 않은 약관의 번호는 버린다. */
    private void insertAgre(Long userId, List<StplatVO> asked, Collection<Long> agreedStplatIds, String agreIp) {
        Set<Long> agreed = agreedStplatIds == null ? Set.of() : Set.copyOf(agreedStplatIds);
        if (asked.stream().anyMatch(s -> isEsntl(s) && !agreed.contains(s.getStplatId()))) {
            // 화면을 열어 둔 사이 새 버전이 시행된 경우도 여기로 온다.
            throw new BadRequestException(
                    "필수 약관에 모두 동의해 주세요. 그 사이 약관이 바뀌었을 수 있으니 새로고침한 뒤 다시 확인해 주세요.");
        }
        UserResponse user = userService.selectUser(userId);
        for (StplatVO stplat : asked) {
            StplatAgreVO agre = new StplatAgreVO();
            agre.setStplatId(stplat.getStplatId());
            agre.setUserId(userId);
            agre.setLoginId(user.loginId());
            agre.setUserNm(user.userNm());
            agre.setAgreYn(agreed.contains(stplat.getStplatId()) ? "Y" : "N");
            agre.setAgreIp(agreIp);
            stplatAgreDAO.insert(agre);
        }
    }

    private static void fill(StplatVO stplat, StplatRequest request) {
        stplat.setStplatNm(request.stplatNm().trim());
        stplat.setStplatCn(request.stplatCn().trim());
        stplat.setEsntlYn(request.esntl() ? "Y" : "N");
        stplat.setAplcDe(request.aplcDe());
    }

    private void check(StplatVO stplat) {
        if (stplat.getAplcDe().isBefore(LocalDate.now())) {
            throw new BadRequestException("시행일은 오늘이나 그 뒤로 정해 주세요.");
        }
        if (stplatDAO.countSameName(stplat.getStplatNm(), stplat.getFrstStplatId()) > 0) {
            throw new DuplicateException("같은 이름의 약관이 있습니다. 내용을 바꾸려면 그 약관에 새 버전을 등록하세요.");
        }
    }

    /** 시행 전 버전을 잠그고 돌려준다. 시행했으면 message 로 거절한다. */
    private StplatVO lockScheduled(Long stplatId, String message) {
        StplatVO stplat = stplatDAO.selectVersionsForUpdate(getStplatOrThrow(stplatId).getFrstStplatId()).stream()
                .filter(v -> v.getStplatId().equals(stplatId))
                .findFirst().orElseThrow(EgovStplatServiceImpl::notFound);
        WorkHistContext.detail(label(stplat));
        if (!isScheduled(stplat, LocalDate.now())) {
            throw new BadRequestException(message);
        }
        return stplat;
    }

    private StplatVO getStplatOrThrow(Long stplatId) {
        return stplatDAO.selectById(stplatId).orElseThrow(EgovStplatServiceImpl::notFound);
    }

    private static boolean isScheduled(StplatVO stplat, LocalDate today) {
        return stplat.getAplcDe().isAfter(today);
    }

    private static boolean isEsntl(StplatVO stplat) {
        return "Y".equals(stplat.getEsntlYn());
    }

    private static String label(StplatVO stplat) {
        return stplat.getStplatNm() + " v" + stplat.getVerNo();
    }

    private static List<StplatContentResponse> toContents(List<StplatVO> stplats) {
        return stplats.stream().map(StplatContentResponse::from).toList();
    }

    private static NotFoundException notFound() {
        return new NotFoundException("약관을 찾을 수 없습니다.");
    }
}
