package com.ldh.backend.cmn.code.service.impl;

import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.ldh.backend.cmn.code.dao.CodeDAO;
import com.ldh.backend.cmn.code.dto.CodeDetailRequest;
import com.ldh.backend.cmn.code.dto.CodeDetailResponse;
import com.ldh.backend.cmn.code.dto.CodeNameResponse;
import com.ldh.backend.cmn.code.dto.CodeRequest;
import com.ldh.backend.cmn.code.dto.CodeResponse;
import com.ldh.backend.cmn.code.service.EgovCodeService;
import com.ldh.backend.cmn.code.util.CodeNames;
import com.ldh.backend.cmn.code.vo.CodeDetailVO;
import com.ldh.backend.cmn.code.vo.CodeVO;
import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.exception.DuplicateException;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.workhist.util.WorkHistContext;

import jakarta.annotation.PostConstruct;

/** 공통코드관리 비즈니스 로직. */
@Service("codeService")
@Transactional(readOnly = true)
public class EgovCodeServiceImpl extends EgovAbstractServiceImpl implements EgovCodeService {

    private final CodeDAO codeDAO;
    private final TransactionTemplate newTransaction;

    public EgovCodeServiceImpl(CodeDAO codeDAO, PlatformTransactionManager transactionManager) {
        this.codeDAO = codeDAO;
        this.newTransaction = new TransactionTemplate(transactionManager);
        this.newTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        this.newTransaction.setReadOnly(true);
    }

    /** 이름을 통째로 다시 읽는다. 겹쳐 불려도 나중에 읽은 것이 남도록 한 번에 하나씩 돈다. */
    @PostConstruct
    synchronized void reloadNames() {
        CodeNames.replaceAll(newTransaction.execute(status -> codeDAO.selectAllDetails()));
    }

    @Override
    public List<CodeResponse> selectCodeList() {
        return codeDAO.selectAll().stream().map(CodeResponse::from).toList();
    }

    @Override
    @Transactional
    public CodeResponse insertCode(CodeRequest request) {
        WorkHistContext.detail(WorkHistContext.label(request.codeNm(), request.codeId()));
        if (codeDAO.selectById(request.codeId()).isPresent()) {
            throw new DuplicateException("이미 쓰고 있는 코드ID입니다.");
        }

        codeDAO.insert(toCode(request));
        leaveaTrace("code inserted: " + request.codeId());
        return CodeResponse.from(getCodeOrThrow(request.codeId()));
    }

    @Override
    @Transactional
    public CodeResponse updateCode(String codeId, CodeRequest request) {
        CodeVO stored = getCodeOrThrow(codeId);
        WorkHistContext.detail(WorkHistContext.change(label(stored),
                WorkHistContext.label(request.codeNm(), request.codeId())));
        if (!codeId.equals(request.codeId())) {
            throw new BadRequestException("코드ID는 바꿀 수 없습니다.");
        }
        checkUsableIfSystem(stored, request.useYnOrDefault());

        codeDAO.update(toCode(request));
        leaveaTrace("code updated: " + codeId);
        return CodeResponse.from(getCodeOrThrow(codeId));
    }

    @Override
    @Transactional
    public void deleteCode(String codeId) {
        CodeVO stored = getCodeOrThrow(codeId);
        WorkHistContext.detail(label(stored));
        checkNotSystem(stored, "지울 수 없습니다.");
        if (stored.getDetailCnt() > 0) {
            throw new BadRequestException(
                    "상세코드가 " + stored.getDetailCnt() + "개 있습니다. 상세코드를 먼저 지워 주세요.");
        }

        codeDAO.delete(codeId);
        leaveaTrace("code deleted: " + codeId);
    }

    @Override
    public List<CodeDetailResponse> selectDetailList(String codeId) {
        getCodeOrThrow(codeId);
        return codeDAO.selectDetails(codeId).stream().map(CodeDetailResponse::from).toList();
    }

    @Override
    public List<CodeNameResponse> selectCodeNames(String codeId) {
        if (!"Y".equals(getCodeOrThrow(codeId).getUseYn())) {
            return List.of();
        }
        return codeDAO.selectDetails(codeId).stream()
                .filter(detail -> "Y".equals(detail.getUseYn()))
                .map(detail -> new CodeNameResponse(detail.getDtlCd(), detail.getDtlNm()))
                .toList();
    }

    @Override
    @Transactional
    public CodeDetailResponse insertDetail(String codeId, CodeDetailRequest request) {
        CodeVO code = getCodeOrThrow(codeId);
        WorkHistContext.detail(label(code) + " - " + WorkHistContext.label(request.dtlNm(), request.dtlCd()));
        checkNotSystem(code, "상세코드를 더할 수 없습니다.");
        if (codeDAO.selectDetail(codeId, request.dtlCd()).isPresent()) {
            throw new DuplicateException("이미 쓰고 있는 상세코드입니다.");
        }

        codeDAO.insertDetail(toDetail(codeId, request));
        reloadNamesAfterCommit();
        leaveaTrace("code detail inserted: " + codeId + "/" + request.dtlCd());
        return CodeDetailResponse.from(getDetailOrThrow(codeId, request.dtlCd()));
    }

    @Override
    @Transactional
    public CodeDetailResponse updateDetail(String codeId, String dtlCd, CodeDetailRequest request) {
        CodeVO code = getCodeOrThrow(codeId);
        CodeDetailVO stored = getDetailOrThrow(codeId, dtlCd);
        WorkHistContext.detail(label(code) + " - " + WorkHistContext.change(label(stored),
                WorkHistContext.label(request.dtlNm(), request.dtlCd())));
        if (!dtlCd.equals(request.dtlCd())) {
            throw new BadRequestException("상세코드는 바꿀 수 없습니다.");
        }
        checkUsableIfSystem(code, request.useYnOrDefault());

        codeDAO.updateDetail(toDetail(codeId, request));
        reloadNamesAfterCommit();
        leaveaTrace("code detail updated: " + codeId + "/" + dtlCd);
        return CodeDetailResponse.from(getDetailOrThrow(codeId, dtlCd));
    }

    @Override
    @Transactional
    public void deleteDetail(String codeId, String dtlCd) {
        CodeVO code = getCodeOrThrow(codeId);
        CodeDetailVO stored = getDetailOrThrow(codeId, dtlCd);
        WorkHistContext.detail(label(code) + " - " + label(stored));
        checkNotSystem(code, "상세코드를 지울 수 없습니다.");

        codeDAO.deleteDetail(codeId, dtlCd);
        reloadNamesAfterCommit();
        leaveaTrace("code detail deleted: " + codeId + "/" + dtlCd);
    }

    /** 되돌려진 이름이 화면에 나오지 않게 DB 가 확정된 뒤에 읽는다. */
    private void reloadNamesAfterCommit() {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                try {
                    reloadNames();
                } catch (RuntimeException e) {
                    // 저장은 이미 끝났다. 여기서 던지면 저장에 실패한 것처럼 보인다.
                    egovLogger.error("공통코드 이름을 다시 읽지 못했다. 다시 저장하거나 재기동하면 반영된다.", e);
                }
            }
        });
    }

    private static CodeVO toCode(CodeRequest request) {
        CodeVO code = new CodeVO();
        code.setCodeId(request.codeId());
        code.setCodeNm(request.codeNm().trim());
        code.setCodeDc(request.codeDc());
        code.setCodeOrdr(request.codeOrdrOrZero());
        code.setUseYn(request.useYnOrDefault());
        return code;
    }

    private static CodeDetailVO toDetail(String codeId, CodeDetailRequest request) {
        CodeDetailVO detail = new CodeDetailVO();
        detail.setCodeId(codeId);
        detail.setDtlCd(request.dtlCd());
        detail.setDtlNm(request.dtlNm().trim());
        detail.setDtlDc(request.dtlDc());
        detail.setDtlOrdr(request.dtlOrdrOrZero());
        detail.setUseYn(request.useYnOrDefault());
        return detail;
    }

    private CodeVO getCodeOrThrow(String codeId) {
        return codeDAO.selectById(codeId)
                .orElseThrow(() -> new NotFoundException("공통코드를 찾을 수 없습니다."));
    }

    private CodeDetailVO getDetailOrThrow(String codeId, String dtlCd) {
        return codeDAO.selectDetail(codeId, dtlCd)
                .orElseThrow(() -> new NotFoundException("상세코드를 찾을 수 없습니다."));
    }

    /** 프로그램이 판단에 쓰는 값이 없어지거나, 프로그램이 모르는 값이 생기지 않게 한다. */
    private static void checkNotSystem(CodeVO code, String denied) {
        if ("Y".equals(code.getSysYn())) {
            throw new BadRequestException("프로그램이 쓰는 코드라 " + denied);
        }
    }

    private static void checkUsableIfSystem(CodeVO code, String useYn) {
        if (!"Y".equals(useYn)) {
            checkNotSystem(code, "미사용으로 바꿀 수 없습니다.");
        }
    }

    private static String label(CodeVO code) {
        return WorkHistContext.label(code.getCodeNm(), code.getCodeId());
    }

    private static String label(CodeDetailVO detail) {
        return WorkHistContext.label(detail.getDtlNm(), detail.getDtlCd());
    }
}
