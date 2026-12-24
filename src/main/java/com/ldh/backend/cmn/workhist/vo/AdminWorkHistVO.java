package com.ldh.backend.cmn.workhist.vo;

/** cmn_admin_work_hist 테이블에 대응하는 VO. */
public class AdminWorkHistVO extends WorkHistVO {

    private static final long serialVersionUID = 1L;

    /** 관리자업무이력 일련번호 */
    private Long adminWorkHistId;

    /** 업무 대상 사용자. PrvcSubject.label 모양이고, 사용자를 다룬 일이 아니면 null */
    private String trgtInfo;

    /** 처리결과 (S:성공, F:실패) */
    private String prcsRsltCd;

    /** 실패사유 (성공이면 null) */
    private String failRsn;

    public Long getAdminWorkHistId() {
        return adminWorkHistId;
    }

    public void setAdminWorkHistId(Long adminWorkHistId) {
        this.adminWorkHistId = adminWorkHistId;
    }

    public String getTrgtInfo() {
        return trgtInfo;
    }

    public void setTrgtInfo(String trgtInfo) {
        this.trgtInfo = trgtInfo;
    }

    public String getPrcsRsltCd() {
        return prcsRsltCd;
    }

    public void setPrcsRsltCd(String prcsRsltCd) {
        this.prcsRsltCd = prcsRsltCd;
    }

    public String getFailRsn() {
        return failRsn;
    }

    public void setFailRsn(String failRsn) {
        this.failRsn = failRsn;
    }
}
