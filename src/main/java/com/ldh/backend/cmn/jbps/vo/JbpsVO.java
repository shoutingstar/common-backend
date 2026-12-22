package com.ldh.backend.cmn.jbps.vo;

import java.io.Serializable;
import java.time.OffsetDateTime;

/** cmn_jbps 테이블에 대응하는 VO. */
public class JbpsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 직위 일련번호 */
    private Long jbpsId;

    /** 직위코드 (중복 불가) */
    private String jbpsCd;

    /** 직위명 */
    private String jbpsNm;

    /** 직위설명 */
    private String jbpsDc;

    /** 직위 정렬순서 (작을수록 먼저) */
    private int jbpsOrdr;

    /** 사용여부 (Y/N) */
    private String useYn;

    /** 등록일시 */
    private OffsetDateTime regDt;

    /** 수정일시 */
    private OffsetDateTime updDt;

    /**
     * 이 직위를 쓰는 사용자 수. cmn_jbps 에는 없는 칸이고 조회할 때 세어서 담는다.
     * 쓰는 사용자가 남아 있는 직위를 지우지 못하게 막는 데 쓴다.
     */
    private int userCnt;

    public Long getJbpsId() {
        return jbpsId;
    }

    public void setJbpsId(Long jbpsId) {
        this.jbpsId = jbpsId;
    }

    public String getJbpsCd() {
        return jbpsCd;
    }

    public void setJbpsCd(String jbpsCd) {
        this.jbpsCd = jbpsCd;
    }

    public String getJbpsNm() {
        return jbpsNm;
    }

    public void setJbpsNm(String jbpsNm) {
        this.jbpsNm = jbpsNm;
    }

    public String getJbpsDc() {
        return jbpsDc;
    }

    public void setJbpsDc(String jbpsDc) {
        this.jbpsDc = jbpsDc;
    }

    public int getJbpsOrdr() {
        return jbpsOrdr;
    }

    public void setJbpsOrdr(int jbpsOrdr) {
        this.jbpsOrdr = jbpsOrdr;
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
