package com.ldh.backend.cmn.administcode.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import com.ldh.backend.cmn.administcode.dao.AdministCodeDAO;
import com.ldh.backend.cmn.administcode.dto.AdministCodePageResponse;
import com.ldh.backend.cmn.administcode.dto.AdministCodeRequest;
import com.ldh.backend.cmn.administcode.dto.AdministCodeResponse;
import com.ldh.backend.cmn.administcode.dto.AdministCodeSearchRequest;
import com.ldh.backend.cmn.administcode.dto.AdministCodeSyncResponse;
import com.ldh.backend.cmn.administcode.dto.LegalDong;
import com.ldh.backend.cmn.administcode.service.EgovAdministCodeService;
import com.ldh.backend.cmn.administcode.service.LegalDongClient;
import com.ldh.backend.cmn.administcode.util.AdministCodeType;
import com.ldh.backend.cmn.administcode.vo.AdministCodeVO;
import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.exception.DuplicateException;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.workhist.util.WorkHistContext;

/**
 * 행정코드관리 비즈니스 로직.
 *
 * 법정동은 공공데이터가 원본이다. 받아 온 줄은 여기서 고쳐도 다음 동기화에 되돌아가므로
 * 사용여부만 바꿀 수 있게 한다. 행정동과 직접 등록한 줄은 관리자가 고치고 지운다.
 */
@Service("administCodeService")
@Transactional(readOnly = true)
public class EgovAdministCodeServiceImpl extends EgovAbstractServiceImpl implements EgovAdministCodeService {

    /** 한 문장에 담을 건수. PostgreSQL 은 한 문장에 값을 65,535개까지만 받는다. */
    private static final int BATCH_SIZE = 500;

    private final AdministCodeDAO administCodeDAO;
    private final LegalDongClient legalDongClient;
    private final TransactionTemplate transactionTemplate;

    public EgovAdministCodeServiceImpl(AdministCodeDAO administCodeDAO, LegalDongClient legalDongClient,
            TransactionTemplate transactionTemplate) {
        this.administCodeDAO = administCodeDAO;
        this.legalDongClient = legalDongClient;
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    public AdministCodePageResponse selectAdministCodeList(AdministCodeSearchRequest search) {
        int page = search.pageOrFirst();
        int size = search.sizeOrDefault();
        long totalCount = administCodeDAO.countList(search.zoneSeCdOrNull(),
                search.namePatternOrNull(), search.codePatternOrNull(), search.useYnOrNull());
        List<AdministCodeResponse> content = administCodeDAO.selectList(search.zoneSeCdOrNull(),
                search.namePatternOrNull(), search.codePatternOrNull(), search.useYnOrNull(),
                Math.multiplyExact(page - 1, size), size)
                .stream().map(AdministCodeResponse::from).toList();
        return AdministCodePageResponse.of(content, page, size, totalCount);
    }

    @Override
    public AdministCodeResponse selectAdministCode(Long administCodeId) {
        return AdministCodeResponse.from(getAdministCodeOrThrow(administCodeId));
    }

    @Override
    @Transactional
    public AdministCodeResponse insertAdministCode(AdministCodeRequest request) {
        WorkHistContext.detail(workDetail(request.zoneSeCd(), request.zoneNm().trim(), request.zoneCd()));
        if (!AdministCodeType.isValidSe(request.zoneSeCd())) {
            throw new BadRequestException("구분을 다시 선택하세요.");
        }
        checkValues(request);
        if (administCodeDAO.countByZoneCd(request.zoneSeCd(), request.zoneCd()) > 0) {
            throw new DuplicateException("이미 등록된 행정코드입니다.");
        }

        AdministCodeVO administCode = new AdministCodeVO();
        administCode.setZoneSeCd(request.zoneSeCd());
        administCode.setZoneCd(request.zoneCd());
        administCode.setSrcSeCd(AdministCodeType.SRC_MANUAL);
        applyRequest(administCode, request);
        administCodeDAO.insert(administCode);

        leaveaTrace("administCode inserted: " + administCode.getAdministCodeId());
        return AdministCodeResponse.from(getAdministCodeOrThrow(administCode.getAdministCodeId()));
    }

    @Override
    @Transactional
    public AdministCodeResponse updateAdministCode(Long administCodeId, AdministCodeRequest request) {
        AdministCodeVO stored = getAdministCodeOrThrow(administCodeId);
        WorkHistContext.detail(WorkHistContext.change(
                workDetail(stored.getZoneSeCd(), stored.getZoneNm(), stored.getZoneCd())
                        + " 사용여부 " + stored.getUseYn(),
                workDetail(stored.getZoneSeCd(), request.zoneNm().trim(), stored.getZoneCd())
                        + " 사용여부 " + request.useYnOrDefault()));

        // 하위 코드가 이 코드값으로 이어져 있다. 바꾸면 끊어지므로 새로 등록하게 한다.
        if (!stored.getZoneSeCd().equals(request.zoneSeCd()) || !stored.getZoneCd().equals(request.zoneCd())) {
            throw new BadRequestException("구분과 행정코드는 바꿀 수 없습니다. 새로 등록해 주세요.");
        }
        if (isFromApi(stored) && !sameAsStored(stored, request)) {
            throw new BadRequestException("공공데이터에서 받은 코드는 사용여부만 바꿀 수 있습니다.");
        }
        checkValues(request);

        applyRequest(stored, request);
        administCodeDAO.update(stored);

        leaveaTrace("administCode updated: " + administCodeId);
        return AdministCodeResponse.from(getAdministCodeOrThrow(administCodeId));
    }

    @Override
    @Transactional
    public void deleteAdministCode(Long administCodeId) {
        AdministCodeVO stored = getAdministCodeOrThrow(administCodeId);
        WorkHistContext.detail(workDetail(stored.getZoneSeCd(), stored.getZoneNm(), stored.getZoneCd()));

        if (isFromApi(stored)) {
            // 지워도 다음 동기화에 다시 들어온다.
            throw new BadRequestException(
                    "공공데이터에서 받은 코드는 지울 수 없습니다. 쓰지 않으려면 사용여부를 N 으로 바꿔 주세요.");
        }
        int childCnt = administCodeDAO.countChildren(stored.getZoneSeCd(), stored.getZoneCd());
        if (childCnt > 0) {
            throw new BadRequestException("이 코드를 상위로 둔 코드가 " + childCnt + "건 있습니다. 먼저 하위 코드를 정리해 주세요.");
        }

        administCodeDAO.delete(administCodeId);
        leaveaTrace("administCode deleted: " + administCodeId);
    }

    /**
     * 받아 오는 데 수십 초가 걸릴 수 있어 그동안 DB 연결을 붙잡지 않는다.
     * 다 받은 뒤에 트랜잭션을 열어 한꺼번에 반영한다.
     */
    @Override
    @Transactional(propagation = Propagation.SUPPORTS)
    public AdministCodeSyncResponse syncLegalDong() {
        WorkHistContext.detail(AdministCodeType.seName(AdministCodeType.SE_LEGAL));
        List<LegalDong> fetched = legalDongClient.fetchAll();
        if (fetched.isEmpty()) {
            throw new BadRequestException("받아 온 법정동코드가 없어 반영하지 않았습니다.");
        }

        AdministCodeSyncResponse result;
        try {
            result = transactionTemplate.execute(status -> reflect(fetched));
        } catch (DuplicateKeyException e) {
            throw new DuplicateException("다른 관리자가 동기화하는 중입니다. 잠시 후 목록을 다시 조회해 주세요.");
        }

        WorkHistContext.detail("법정동 " + result.fetched() + "건 확인, 추가 " + result.inserted()
                + "건, 변경 " + result.updated() + "건, 폐지 " + result.abolished() + "건");
        leaveaTrace("legalDong synced: " + result);
        return result;
    }

    @Override
    public boolean isSyncAvailable() {
        return legalDongClient.isConfigured();
    }

    /** 받아 온 전체와 저장된 것을 견줘 달라진 줄만 고친다. */
    private AdministCodeSyncResponse reflect(List<LegalDong> fetched) {
        Map<String, AdministCodeVO> storedByCd = administCodeDAO.selectAllBySe(AdministCodeType.SE_LEGAL).stream()
                .collect(Collectors.toMap(AdministCodeVO::getZoneCd, Function.identity()));

        List<AdministCodeVO> inserts = new ArrayList<>();
        Set<String> fetchedCds = new HashSet<>();
        int updated = 0;
        for (LegalDong region : fetched) {
            fetchedCds.add(region.zoneCd());
            AdministCodeVO stored = storedByCd.get(region.zoneCd());
            if (stored == null) {
                AdministCodeVO created = new AdministCodeVO();
                created.setZoneSeCd(AdministCodeType.SE_LEGAL);
                created.setZoneCd(region.zoneCd());
                created.setUseYn("Y");
                applyRegion(created, region);
                inserts.add(created);
            } else if (!isUpToDate(stored, region)) {
                // 폐지됐던 코드가 다시 내려오면 살린다. 관리자가 꺼 둔 것(폐지일 없음)은 그대로 둔다.
                if (stored.getAblDe() != null) {
                    stored.setUseYn("Y");
                }
                applyRegion(stored, region);
                administCodeDAO.update(stored);
                updated++;
            }
        }
        inBatches(inserts, administCodeDAO::insertAll);

        // API 는 지금 쓰이는 코드만 준다. 전에 받았는데 이번에 없으면 폐지된 것이다.
        // 직접 등록한 줄은 원래 API 에 없을 수 있으므로 건드리지 않는다.
        List<Long> abolishedIds = storedByCd.values().stream()
                .filter(stored -> isFromApi(stored) && stored.getAblDe() == null)
                .filter(stored -> !fetchedCds.contains(stored.getZoneCd()))
                .map(AdministCodeVO::getAdministCodeId)
                .toList();
        LocalDate today = LocalDate.now();
        inBatches(abolishedIds, ids -> administCodeDAO.updateAbolished(ids, today));

        return new AdministCodeSyncResponse(fetched.size(), inserts.size(), updated, abolishedIds.size());
    }

    private static <T> void inBatches(List<T> items, Consumer<List<T>> work) {
        for (int from = 0; from < items.size(); from += BATCH_SIZE) {
            work.accept(items.subList(from, Math.min(from + BATCH_SIZE, items.size())));
        }
    }

    private boolean isUpToDate(AdministCodeVO stored, LegalDong region) {
        return isFromApi(stored)
                && stored.getAblDe() == null
                && stored.getZoneNm().equals(region.zoneNm())
                && Objects.equals(stored.getUpperZoneCd(), region.upperZoneCd())
                && Objects.equals(stored.getCreatDe(), region.creatDe());
    }

    private void applyRegion(AdministCodeVO administCode, LegalDong region) {
        administCode.setZoneNm(region.zoneNm());
        administCode.setUpperZoneCd(region.upperZoneCd());
        administCode.setCreatDe(region.creatDe());
        administCode.setAblDe(null);
        administCode.setSrcSeCd(AdministCodeType.SRC_API);
    }

    private void applyRequest(AdministCodeVO administCode, AdministCodeRequest request) {
        administCode.setZoneNm(request.zoneNm().trim());
        administCode.setUpperZoneCd(request.upperZoneCdOrNull());
        administCode.setCreatDe(request.creatDe());
        administCode.setAblDe(request.ablDe());
        administCode.setUseYn(request.useYnOrDefault());
    }

    private boolean sameAsStored(AdministCodeVO stored, AdministCodeRequest request) {
        return stored.getZoneNm().equals(request.zoneNm().trim())
                && Objects.equals(stored.getUpperZoneCd(), request.upperZoneCdOrNull())
                && Objects.equals(stored.getCreatDe(), request.creatDe())
                && Objects.equals(stored.getAblDe(), request.ablDe());
    }

    private void checkValues(AdministCodeRequest request) {
        if (request.creatDe() != null && request.ablDe() != null && request.ablDe().isBefore(request.creatDe())) {
            throw new BadRequestException("폐지일이 생성일보다 빠릅니다.");
        }
        if ("Y".equals(request.useYnOrDefault()) && request.ablDe() != null
                && !request.ablDe().isAfter(LocalDate.now())) {
            throw new BadRequestException("폐지된 코드는 사용여부를 N 으로 두어야 합니다.");
        }
        String upperZoneCd = request.upperZoneCdOrNull();
        if (upperZoneCd == null) {
            return;
        }
        if (upperZoneCd.equals(request.zoneCd())) {
            throw new BadRequestException("자기 자신을 상위코드로 둘 수 없습니다.");
        }
        // 시·도와 시·군·구는 법정동에 이미 있다. 행정동도 그것을 상위로 쓸 수 있게 한다.
        if (administCodeDAO.countByZoneCd(request.zoneSeCd(), upperZoneCd) == 0
                && administCodeDAO.countByZoneCd(AdministCodeType.SE_LEGAL, upperZoneCd) == 0) {
            throw new BadRequestException("상위코드 " + upperZoneCd + " 이(가) 등록되어 있지 않습니다.");
        }
    }

    private boolean isFromApi(AdministCodeVO administCode) {
        return AdministCodeType.SRC_API.equals(administCode.getSrcSeCd());
    }

    /** 업무 이력에 적을 내용. '법정동 서울특별시 종로구(1111000000)' */
    private String workDetail(String zoneSeCd, String zoneNm, String zoneCd) {
        return AdministCodeType.seName(zoneSeCd) + " " + WorkHistContext.label(zoneNm, zoneCd);
    }

    private AdministCodeVO getAdministCodeOrThrow(Long administCodeId) {
        return administCodeDAO.selectById(administCodeId)
                .orElseThrow(() -> new NotFoundException("행정코드를 찾을 수 없습니다."));
    }
}
