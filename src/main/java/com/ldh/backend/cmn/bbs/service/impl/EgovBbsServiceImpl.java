package com.ldh.backend.cmn.bbs.service.impl;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.accesshist.util.PrvcSubject;
import com.ldh.backend.cmn.bbs.dao.BbsDAO;
import com.ldh.backend.cmn.bbs.dto.BbsFileDownload;
import com.ldh.backend.cmn.bbs.dto.BbsListResponse;
import com.ldh.backend.cmn.bbs.dto.BbsRequest;
import com.ldh.backend.cmn.bbs.dto.BbsResponse;
import com.ldh.backend.cmn.bbs.dto.BbsSearchRequest;
import com.ldh.backend.cmn.bbs.dto.NoticePopupResponse;
import com.ldh.backend.cmn.bbs.service.EgovBbsService;
import com.ldh.backend.cmn.bbs.util.BbsCode;
import com.ldh.backend.cmn.bbs.vo.BbsFileVO;
import com.ldh.backend.cmn.bbs.vo.BbsVO;
import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.exception.ForbiddenException;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.user.service.EgovUserService;
import com.ldh.backend.cmn.util.AttachFileStore;
import com.ldh.backend.cmn.util.AttachFileStore.StoredFile;
import com.ldh.backend.cmn.workhist.util.WorkHistContext;

/** 게시판 비즈니스 로직. */
@Service("bbsService")
@Transactional(readOnly = true)
public class EgovBbsServiceImpl extends EgovAbstractServiceImpl implements EgovBbsService {

    /** 첨부파일을 둘 하위 폴더. */
    private static final String BBS_DIR = "bbs";
    /** 글 하나에 붙일 수 있는 파일 수. */
    private static final int MAX_FILES = 5;

    private final BbsDAO bbsDAO;
    private final AttachFileStore fileStore;
    private final EgovUserService userService;

    public EgovBbsServiceImpl(BbsDAO bbsDAO, AttachFileStore fileStore, EgovUserService userService) {
        this.bbsDAO = bbsDAO;
        this.fileStore = fileStore;
        this.userService = userService;
    }

    @Override
    public AccessHistPageResponse<BbsListResponse> selectBbsList(String bbsSeCd, BbsSearchRequest request) {
        String ntcTyCd = request.ntcTyCdOrNull();
        String pattern = request.patternOrNull();
        return AccessHistPageResponse.of(
                bbsDAO.selectList(bbsSeCd, ntcTyCd, pattern, request.offset(), request.sizeOrDefault()).stream()
                        .map(BbsListResponse::from).toList(),
                request.pageOrFirst(), request.sizeOrDefault(), bbsDAO.countList(bbsSeCd, ntcTyCd, pattern));
    }

    @Override
    public List<NoticePopupResponse> selectNoticePopupList() {
        return bbsDAO.selectPopups(BbsCode.SE_NOTICE, LocalDate.now()).stream()
                .map(NoticePopupResponse::from).toList();
    }

    @Override
    @Transactional
    public BbsResponse selectBbs(String bbsSeCd, Long userId, Long bbsId) {
        getBbsOrThrow(bbsSeCd, bbsId);
        bbsDAO.updateInqireCo(bbsId);
        return toResponse(bbsSeCd, userId, bbsId);
    }

    @Override
    public BbsFileDownload selectBbsFile(String bbsSeCd, Long bbsId, Long fileId) {
        BbsVO bbs = getBbsOrThrow(bbsSeCd, bbsId);
        BbsFileVO file = bbsDAO.selectFiles(bbsId).stream()
                .filter(f -> f.getFileId().equals(fileId))
                .findFirst()
                .orElseThrow(EgovBbsServiceImpl::fileNotFound);
        WorkHistContext.detail(bbs.getBbsSj() + " - " + file.getOrgnlFileNm());

        Path path = fileStore.find(file.getFilePath());
        if (path == null) {
            throw fileNotFound();
        }
        return new BbsFileDownload(file.getOrgnlFileNm(), path);
    }

    @Override
    @Transactional
    public BbsResponse insertBbs(String bbsSeCd, Long userId, BbsRequest request, List<MultipartFile> files) {
        WorkHistContext.detail(request.bbsSj().trim());
        if (isNotice(bbsSeCd) && !userService.isAdmin(userId)) {
            throw new ForbiddenException("공지사항은 관리자만 쓸 수 있습니다.");
        }

        BbsVO bbs = new BbsVO();
        bbs.setBbsSeCd(bbsSeCd);
        bbs.setUserId(userId);
        fill(bbs, request);
        bbsDAO.insert(bbs);
        addFiles(bbs.getBbsId(), 0, files);

        leaveaTrace("bbs inserted: " + bbs.getBbsId());
        return toResponse(bbsSeCd, userId, bbs.getBbsId());
    }

    @Override
    @Transactional
    public BbsResponse updateBbs(String bbsSeCd, Long userId, Long bbsId, BbsRequest request,
            List<MultipartFile> files) {
        bbsDAO.lock(bbsId);
        BbsVO bbs = getBbsOrThrow(bbsSeCd, bbsId);
        WorkHistContext.detail(WorkHistContext.change(bbs.getBbsSj(), request.bbsSj().trim()));
        if (!canEdit(bbs, userId, userService.isAdmin(userId))) {
            throw new ForbiddenException("고칠 수 없는 글입니다.");
        }

        fill(bbs, request);
        bbsDAO.update(bbs);
        addFiles(bbsId, removeFiles(bbsId, request.removeFileIdSet()), files);

        leaveaTrace("bbs updated: " + bbsId);
        return toResponse(bbsSeCd, userId, bbsId);
    }

    @Override
    @Transactional
    public void deleteBbs(String bbsSeCd, Long userId, Long bbsId) {
        bbsDAO.lock(bbsId);
        BbsVO bbs = getBbsOrThrow(bbsSeCd, bbsId);
        WorkHistContext.detail(bbs.getBbsSj());
        if (!bbs.getUserId().equals(userId)) {
            WorkHistContext.target(PrvcSubject.label(bbs.getUserNm(), bbs.getLoginId()));
        }
        if (!canDelete(bbs, userId, userService.isAdmin(userId))) {
            throw new ForbiddenException("지울 수 없는 글입니다.");
        }

        bbsDAO.selectFiles(bbsId).forEach(file -> fileStore.deleteAfterCommit(file.getFilePath()));
        bbsDAO.deleteFiles(bbsId);
        bbsDAO.delete(bbsId);
        leaveaTrace("bbs deleted: " + bbsId + ", by=" + userId);
    }

    /** 고정·유형·팝업은 공지사항에만 있다. 자유게시판으로 보내온 값은 버린다. */
    private static void fill(BbsVO bbs, BbsRequest request) {
        boolean notice = isNotice(bbs.getBbsSeCd());
        boolean popup = notice && request.popup();
        if (popup) {
            checkPopupPeriod(request.popupBgngDe(), request.popupEndDe());
        }
        bbs.setBbsSj(request.bbsSj().trim());
        bbs.setBbsCn(request.bbsCn().trim());
        bbs.setTopFixYn(notice && request.topFix() ? "Y" : "N");
        bbs.setNtcTyCd(notice ? request.ntcTyCdOrDefault() : BbsCode.TY_NORMAL);
        bbs.setPopupYn(popup ? "Y" : "N");
        bbs.setPopupBgngDe(popup ? request.popupBgngDe() : null);
        bbs.setPopupEndDe(popup ? request.popupEndDe() : null);
    }

    /** 끝나는 날을 비워 두면 내리는 것을 잊은 팝업이 계속 뜬다. 그래서 둘 다 받는다. */
    private static void checkPopupPeriod(LocalDate bgngDe, LocalDate endDe) {
        if (bgngDe == null || endDe == null) {
            throw new BadRequestException("팝업을 띄울 기간을 입력하세요.");
        }
        if (endDe.isBefore(bgngDe)) {
            throw new BadRequestException("팝업 종료일이 시작일보다 빠릅니다.");
        }
    }

    /** 고른 첨부파일을 떼고 남은 수를 돌려준다. 이 글의 것이 아닌 번호는 무시한다. */
    private int removeFiles(Long bbsId, Set<Long> fileIds) {
        int left = 0;
        for (BbsFileVO file : bbsDAO.selectFiles(bbsId)) {
            if (fileIds.contains(file.getFileId())) {
                bbsDAO.deleteFile(file.getFileId());
                fileStore.deleteAfterCommit(file.getFilePath());
            } else {
                left++;
            }
        }
        return left;
    }

    private void addFiles(Long bbsId, int existing, List<MultipartFile> files) {
        if (files == null) {
            return;
        }
        if (existing + files.size() > MAX_FILES) {
            throw new BadRequestException("첨부파일은 " + MAX_FILES + "개까지 올릴 수 있습니다.");
        }
        for (MultipartFile file : files) {
            StoredFile stored = fileStore.save(BBS_DIR, String.valueOf(bbsId), file);
            BbsFileVO vo = new BbsFileVO();
            vo.setBbsId(bbsId);
            vo.setOrgnlFileNm(stored.fileName());
            vo.setFilePath(stored.path());
            vo.setFileSize(stored.size());
            bbsDAO.insertFile(vo);
        }
    }

    private BbsResponse toResponse(String bbsSeCd, Long userId, Long bbsId) {
        BbsVO bbs = getBbsOrThrow(bbsSeCd, bbsId);
        boolean admin = userService.isAdmin(userId);
        return BbsResponse.of(bbs, bbsDAO.selectFiles(bbsId),
                canEdit(bbs, userId, admin), canDelete(bbs, userId, admin));
    }

    /** 남이 쓴 자유게시판 글은 관리자도 고치지 못한다. 쓴 사람이 하지 않은 말이 그 이름으로 남는다. */
    private static boolean canEdit(BbsVO bbs, Long userId, boolean admin) {
        return isNotice(bbs.getBbsSeCd()) ? admin : bbs.getUserId().equals(userId);
    }

    private static boolean canDelete(BbsVO bbs, Long userId, boolean admin) {
        return admin || canEdit(bbs, userId, false);
    }

    private static boolean isNotice(String bbsSeCd) {
        return BbsCode.SE_NOTICE.equals(bbsSeCd);
    }

    private BbsVO getBbsOrThrow(String bbsSeCd, Long bbsId) {
        return bbsDAO.selectById(bbsSeCd, bbsId)
                .orElseThrow(() -> new NotFoundException("글을 찾을 수 없습니다."));
    }

    private static NotFoundException fileNotFound() {
        return new NotFoundException("첨부파일을 찾을 수 없습니다.");
    }
}
