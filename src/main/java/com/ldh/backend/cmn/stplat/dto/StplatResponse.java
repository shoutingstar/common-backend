package com.ldh.backend.cmn.stplat.dto;

import java.time.LocalDate;

import com.ldh.backend.cmn.stplat.util.StplatStatus;
import com.ldh.backend.cmn.stplat.vo.StplatVO;

/**
 * 약관관리 목록의 한 줄(버전 하나). 내용은 담지 않는다.
 *
 * @param frstStplatId 어느 약관의 버전인지. 그 약관의 첫 버전 번호다.
 * @param editable     고치고 지울 수 있는지. 시행 전 버전만 된다.
 * @param latest       그 약관의 마지막 버전인지. 새 버전과 사용여부는 이 줄에서 다룬다.
 * @param agreCnt      동의한 사람 수
 */
public record StplatResponse(
        Long stplatId,
        Long frstStplatId,
        String stplatNm,
        Integer verNo,
        boolean esntl,
        LocalDate aplcDe,
        String useYn,
        String sttsNm,
        boolean editable,
        boolean latest,
        Integer agreCnt) {

    public static StplatResponse of(StplatVO vo, StplatStatus status, boolean editable, boolean latest) {
        return new StplatResponse(vo.getStplatId(), vo.getFrstStplatId(), vo.getStplatNm(), vo.getVerNo(),
                "Y".equals(vo.getEsntlYn()), vo.getAplcDe(), vo.getUseYn(), status.label(),
                editable, latest, vo.getAgreCnt());
    }
}
