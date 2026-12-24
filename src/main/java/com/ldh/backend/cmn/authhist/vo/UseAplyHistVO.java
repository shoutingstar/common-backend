package com.ldh.backend.cmn.authhist.vo;

import java.io.Serializable;
import java.time.OffsetDateTime;

/** cmn_use_aply_hist 테이블에 대응하는 VO. */
public class UseAplyHistVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 이용신청이력 일련번호 */
    private Long useAplyHistId;

    /** 신청 일시 */
    private OffsetDateTime aplyDt;

    /** 신청한 사용자 일련번호 */
    private Long userId;

    /** 신청한 사용자 아이디 */
    private String loginId;

    /** 신청 당시 이름 */
    private String userNm;

    /** 신청 당시 부서명 */
    private String deptNm;

    /** 신청 당시 담당 업무 */
    private String chrgWork;

    /** 신청자 접속지 IP */
    private String aplyIp;

    /** 신청한 계정권한코드 */
    private String aplyAuthCd;

    /** 신청한 업무권한명 (신청하지 않았으면 NULL) */
    private String aplyWorkAuthNm;

    /** 승인결과 (W:승인대기, A:승인, R:반려) */
    private String aprvRsltCd;

    /** 승인·반려 처리 일시 (대기 중이면 NULL) */
    private OffsetDateTime aprvDt;

    /** 처리한 관리자 일련번호 */
    private Long mngrUserId;

    /** 처리한 관리자 아이디 */
    private String mngrLoginId;

    /** 처리 당시 관리자 이름 */
    private String mngrNm;

    /** 처리 사유 */
    private String prcsRsn;

    /** 처리한 관리자 접속지 IP */
    private String prcsIp;

    /** 신청한 계정권한명. cmn_authority 를 조인해 읽는다 */
    private String aplyAuthNm;

    public Long getUseAplyHistId() {
        return useAplyHistId;
    }

    public void setUseAplyHistId(Long useAplyHistId) {
        this.useAplyHistId = useAplyHistId;
    }

    public OffsetDateTime getAplyDt() {
        return aplyDt;
    }

    public void setAplyDt(OffsetDateTime aplyDt) {
        this.aplyDt = aplyDt;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getLoginId() {
        return loginId;
    }

    public void setLoginId(String loginId) {
        this.loginId = loginId;
    }

    public String getUserNm() {
        return userNm;
    }

    public void setUserNm(String userNm) {
        this.userNm = userNm;
    }

    public String getDeptNm() {
        return deptNm;
    }

    public void setDeptNm(String deptNm) {
        this.deptNm = deptNm;
    }

    public String getChrgWork() {
        return chrgWork;
    }

    public void setChrgWork(String chrgWork) {
        this.chrgWork = chrgWork;
    }

    public String getAplyIp() {
        return aplyIp;
    }

    public void setAplyIp(String aplyIp) {
        this.aplyIp = aplyIp;
    }

    public String getAplyAuthCd() {
        return aplyAuthCd;
    }

    public void setAplyAuthCd(String aplyAuthCd) {
        this.aplyAuthCd = aplyAuthCd;
    }

    public String getAplyWorkAuthNm() {
        return aplyWorkAuthNm;
    }

    public void setAplyWorkAuthNm(String aplyWorkAuthNm) {
        this.aplyWorkAuthNm = aplyWorkAuthNm;
    }

    public String getAprvRsltCd() {
        return aprvRsltCd;
    }

    public void setAprvRsltCd(String aprvRsltCd) {
        this.aprvRsltCd = aprvRsltCd;
    }

    public OffsetDateTime getAprvDt() {
        return aprvDt;
    }

    public void setAprvDt(OffsetDateTime aprvDt) {
        this.aprvDt = aprvDt;
    }

    public Long getMngrUserId() {
        return mngrUserId;
    }

    public void setMngrUserId(Long mngrUserId) {
        this.mngrUserId = mngrUserId;
    }

    public String getMngrLoginId() {
        return mngrLoginId;
    }

    public void setMngrLoginId(String mngrLoginId) {
        this.mngrLoginId = mngrLoginId;
    }

    public String getMngrNm() {
        return mngrNm;
    }

    public void setMngrNm(String mngrNm) {
        this.mngrNm = mngrNm;
    }

    public String getPrcsRsn() {
        return prcsRsn;
    }

    public void setPrcsRsn(String prcsRsn) {
        this.prcsRsn = prcsRsn;
    }

    public String getPrcsIp() {
        return prcsIp;
    }

    public void setPrcsIp(String prcsIp) {
        this.prcsIp = prcsIp;
    }

    public String getAplyAuthNm() {
        return aplyAuthNm;
    }

    public void setAplyAuthNm(String aplyAuthNm) {
        this.aplyAuthNm = aplyAuthNm;
    }
}
