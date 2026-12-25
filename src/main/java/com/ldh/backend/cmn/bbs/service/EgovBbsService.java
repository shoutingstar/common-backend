package com.ldh.backend.cmn.bbs.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.bbs.dto.BbsFileDownload;
import com.ldh.backend.cmn.bbs.dto.BbsListResponse;
import com.ldh.backend.cmn.bbs.dto.BbsRequest;
import com.ldh.backend.cmn.bbs.dto.BbsResponse;
import com.ldh.backend.cmn.bbs.dto.BbsSearchRequest;
import com.ldh.backend.cmn.bbs.dto.NoticePopupResponse;

/**
 * 게시판 서비스. bbsSeCd(BbsCode)로 공지사항과 자유게시판을 가른다. 다른 게시판의 글 번호를 넣으면 404 다.
 *
 * 공지사항은 관리자만 쓰고 고치고 지운다.
 * 자유게시판은 누구나 쓰고, 고치는 것은 쓴 사람만, 지우는 것은 쓴 사람과 관리자가 한다.
 */
public interface EgovBbsService {

    AccessHistPageResponse<BbsListResponse> selectBbsList(String bbsSeCd, BbsSearchRequest request);

    /** 오늘 메인화면에 팝업으로 띄울 공지. */
    List<NoticePopupResponse> selectNoticePopupList();

    /** 글을 열어 본다. 조회수가 하나 오른다. */
    BbsResponse selectBbs(String bbsSeCd, Long userId, Long bbsId);

    BbsFileDownload selectBbsFile(String bbsSeCd, Long bbsId, Long fileId);

    BbsResponse insertBbs(String bbsSeCd, Long userId, BbsRequest request, List<MultipartFile> files);

    BbsResponse updateBbs(String bbsSeCd, Long userId, Long bbsId, BbsRequest request, List<MultipartFile> files);

    void deleteBbs(String bbsSeCd, Long userId, Long bbsId);
}
