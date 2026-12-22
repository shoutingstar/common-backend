package com.ldh.backend.cmn.dept.vo;

import java.io.Serializable;
import java.time.OffsetDateTime;

/** cmn_dept 테이블에 대응하는 VO. */
public class DeptVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 부서 일련번호 */
    private Long deptId;

    /** 부서코드 (중복 불가) */
    private String deptCd;

    /** 부서명 */
    private String deptNm;

    /** 부서설명 */
    private String deptDc;

    /** 부서 정렬순서 (작을수록 먼저) */
    private int deptOrdr;

    /** 사용여부 (Y/N) */
    private String useYn;

    /** 등록일시 */
    private OffsetDateTime regDt;

    /** 수정일시 */
    private OffsetDateTime updDt;

    /**
     * 이 부서에 속한 사용자 수. cmn_dept 에는 없는 칸이고 조회할 때 세어서 담는다.
     * 소속이 남아 있는 부서를 지우지 못하게 막는 데 쓴다.
     */
    private int userCnt;

    public Long getDeptId() {
        return deptId;
    }

    public void setDeptId(Long deptId) {
        this.deptId = deptId;
    }

    public String getDeptCd() {
        return deptCd;
    }

    public void setDeptCd(String deptCd) {
        this.deptCd = deptCd;
    }

    public String getDeptNm() {
        return deptNm;
    }

    public void setDeptNm(String deptNm) {
        this.deptNm = deptNm;
    }

    public String getDeptDc() {
        return deptDc;
    }

    public void setDeptDc(String deptDc) {
        this.deptDc = deptDc;
    }

    public int getDeptOrdr() {
        return deptOrdr;
    }

    public void setDeptOrdr(int deptOrdr) {
        this.deptOrdr = deptOrdr;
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
