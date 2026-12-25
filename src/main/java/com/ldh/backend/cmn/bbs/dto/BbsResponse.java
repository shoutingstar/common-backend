package com.ldh.backend.cmn.bbs.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import com.ldh.backend.cmn.bbs.vo.BbsFileVO;
import com.ldh.backend.cmn.bbs.vo.BbsVO;

/**
 * 게시글 한 건.
 *
 * @param editable  지금 보는 사람이 고칠 수 있는지. 화면이 따로 계산하지 않게 서버가 정해 준다.
 * @param deletable 지금 보는 사람이 지울 수 있는지
 */
public record BbsResponse(
        Long bbsId,
        String bbsSj,
        String bbsCn,
        boolean topFix,
        String ntcTyCd,
        String ntcTyNm,
        boolean popup,
        LocalDate popupBgngDe,
        LocalDate popupEndDe,
        String userNm,
        Integer inqireCo,
        List<File> files,
        boolean editable,
        boolean deletable,
        OffsetDateTime regDt,
        OffsetDateTime updDt) {

    /** 첨부파일 하나. 저장 경로는 주지 않는다. */
    public record File(Long fileId, String fileNm, Long fileSize) {
    }

    public static BbsResponse of(BbsVO vo, List<BbsFileVO> files, boolean editable, boolean deletable) {
        return new BbsResponse(vo.getBbsId(), vo.getBbsSj(), vo.getBbsCn(), "Y".equals(vo.getTopFixYn()),
                vo.getNtcTyCd(), vo.getNtcTyNm(),
                "Y".equals(vo.getPopupYn()), vo.getPopupBgngDe(), vo.getPopupEndDe(),
                vo.getUserNm(), vo.getInqireCo(),
                files.stream().map(f -> new File(f.getFileId(), f.getOrgnlFileNm(), f.getFileSize())).toList(),
                editable, deletable, vo.getRegDt(), vo.getUpdDt());
    }
}
