package com.ldh.backend.cmn.bbs.vo;

import java.time.OffsetDateTime;

/** 게시글 첨부파일 (cmn_bbs_file). */
public class BbsFileVO {

    private Long fileId;
    private Long bbsId;
    /** 올린 사람이 붙인 이름. 보여 주고 내려줄 때만 쓴다. */
    private String orgnlFileNm;
    /** 업로드 폴더 기준 경로. 서버가 지은 이름이다. */
    private String filePath;
    private Long fileSize;
    private OffsetDateTime regDt;

    public Long getFileId() {
        return fileId;
    }

    public void setFileId(Long fileId) {
        this.fileId = fileId;
    }

    public Long getBbsId() {
        return bbsId;
    }

    public void setBbsId(Long bbsId) {
        this.bbsId = bbsId;
    }

    public String getOrgnlFileNm() {
        return orgnlFileNm;
    }

    public void setOrgnlFileNm(String orgnlFileNm) {
        this.orgnlFileNm = orgnlFileNm;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public OffsetDateTime getRegDt() {
        return regDt;
    }

    public void setRegDt(OffsetDateTime regDt) {
        this.regDt = regDt;
    }
}
