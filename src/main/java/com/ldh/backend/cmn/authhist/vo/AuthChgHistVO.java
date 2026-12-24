package com.ldh.backend.cmn.authhist.vo;

import java.io.Serializable;
import java.time.OffsetDateTime;

/** cmn_auth_chg_hist 테이블에 대응하는 VO. */
public class AuthChgHistVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 권한변경이력 일련번호 */
    private Long authChgHistId;

    /** 변경 일시 */
    private OffsetDateTime chgDt;

    /** 변경 전 계정권한코드 */
    private String bfrAuthCd;

    /** 변경 전 업무권한명 (없었으면 NULL) */
    private String bfrWorkAuthNm;

    /** 변경 후 계정권한코드 */
    private String aftAuthCd;

    /** 변경 후 업무권한명 (없으면 NULL) */
    private String aftWorkAuthNm;

    /** 권한이 바뀐 사용자 일련번호 */
    private Long userId;

    /** 권한이 바뀐 사용자 아이디 */
    private String loginId;

    /** 변경 당시 이름 */
    private String userNm;

    /** 변경 당시 부서명 */
    private String deptNm;

    /** 변경 당시 담당 업무 */
    private String chrgWork;

    /** 바꾼 관리자 일련번호 */
    private Long mngrUserId;

    /** 바꾼 관리자 아이디 */
    private String mngrLoginId;

    /** 변경 당시 관리자 이름 */
    private String mngrNm;

    /** 처리 사유 */
    private String prcsRsn;

    /** 바꾼 관리자 접속지 IP */
    private String prcsIp;

    /** 변경 전 계정권한명. cmn_authority 를 조인해 읽는다 */
    private String bfrAuthNm;

    /** 변경 후 계정권한명. cmn_authority 를 조인해 읽는다 */
    private String aftAuthNm;

    public Long getAuthChgHistId() {
        return authChgHistId;
    }

    public void setAuthChgHistId(Long authChgHistId) {
        this.authChgHistId = authChgHistId;
    }

    public OffsetDateTime getChgDt() {
        return chgDt;
    }

    public void setChgDt(OffsetDateTime chgDt) {
        this.chgDt = chgDt;
    }

    public String getBfrAuthCd() {
        return bfrAuthCd;
    }

    public void setBfrAuthCd(String bfrAuthCd) {
        this.bfrAuthCd = bfrAuthCd;
    }

    public String getBfrWorkAuthNm() {
        return bfrWorkAuthNm;
    }

    public void setBfrWorkAuthNm(String bfrWorkAuthNm) {
        this.bfrWorkAuthNm = bfrWorkAuthNm;
    }

    public String getAftAuthCd() {
        return aftAuthCd;
    }

    public void setAftAuthCd(String aftAuthCd) {
        this.aftAuthCd = aftAuthCd;
    }

    public String getAftWorkAuthNm() {
        return aftWorkAuthNm;
    }

    public void setAftWorkAuthNm(String aftWorkAuthNm) {
        this.aftWorkAuthNm = aftWorkAuthNm;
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

    public String getBfrAuthNm() {
        return bfrAuthNm;
    }

    public void setBfrAuthNm(String bfrAuthNm) {
        this.bfrAuthNm = bfrAuthNm;
    }

    public String getAftAuthNm() {
        return aftAuthNm;
    }

    public void setAftAuthNm(String aftAuthNm) {
        this.aftAuthNm = aftAuthNm;
    }
}
