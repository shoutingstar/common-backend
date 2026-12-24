package com.ldh.backend.cmn.workauth.vo;

import java.io.Serializable;
import java.time.OffsetDateTime;

/** cmn_work_authority 테이블에 대응하는 VO. */
public class WorkAuthVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 업무권한 일련번호 */
    private Long workAuthId;

    /** 업무권한코드 (중복 불가) */
    private String workAuthCd;

    /** 업무권한명 */
    private String workAuthNm;

    /** 업무권한설명 */
    private String workAuthDc;

    /** 업무권한 정렬순서 (작을수록 먼저) */
    private int workAuthOrdr;

    /** 사용여부 (Y/N) */
    private String useYn;

    /** 등록일시 */
    private OffsetDateTime regDt;

    /** 수정일시 */
    private OffsetDateTime updDt;

    /**
     * 이 업무권한을 쓰는 사용자 수. cmn_work_authority 에는 없는 칸이고 조회할 때 세어서 담는다.
     * 쓰는 사용자가 남아 있는 업무권한을 지우지 못하게 막는 데 쓴다.
     */
    private int userCnt;

    public Long getWorkAuthId() {
        return workAuthId;
    }

    public void setWorkAuthId(Long workAuthId) {
        this.workAuthId = workAuthId;
    }

    public String getWorkAuthCd() {
        return workAuthCd;
    }

    public void setWorkAuthCd(String workAuthCd) {
        this.workAuthCd = workAuthCd;
    }

    public String getWorkAuthNm() {
        return workAuthNm;
    }

    public void setWorkAuthNm(String workAuthNm) {
        this.workAuthNm = workAuthNm;
    }

    public String getWorkAuthDc() {
        return workAuthDc;
    }

    public void setWorkAuthDc(String workAuthDc) {
        this.workAuthDc = workAuthDc;
    }

    public int getWorkAuthOrdr() {
        return workAuthOrdr;
    }

    public void setWorkAuthOrdr(int workAuthOrdr) {
        this.workAuthOrdr = workAuthOrdr;
    }

    public String getUseYn() {
        return useYn;
    }

    public void setUseYn(String useYn) {
        this.useYn = useYn;
    }

    public OffsetDateTime getRegDt() {
        return regDt;
    }

    public void setRegDt(OffsetDateTime regDt) {
        this.regDt = regDt;
    }

    public OffsetDateTime getUpdDt() {
        return updDt;
    }

    public void setUpdDt(OffsetDateTime updDt) {
        this.updDt = updDt;
    }

    public int getUserCnt() {
        return userCnt;
    }

    public void setUserCnt(int userCnt) {
        this.userCnt = userCnt;
    }
}
