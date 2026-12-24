package com.ldh.backend.cmn.accesshist.vo;

import java.io.Serializable;
import java.time.OffsetDateTime;

/** cmn_access_hist 테이블에 대응하는 VO. */
public class AccessHistVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 접속이력 일련번호 */
    private Long accessHistId;

    /** 사용자 일련번호 (없는 아이디로 실패하면 null) */
    private Long userId;

    /** 로그인에 쓴 아이디 (입력값 그대로) */
    private String loginId;

    /** 접속 당시 사용자명 */
    private String userNm;

    /** 접속 당시 권한코드 */
    private String authCd;

    /**
     * 권한명. cmn_authority 를 조인해 읽는다.
     * 코드가 가리키는 이름을 보여 주려는 것이라 당시 값을 적어 두지 않는다.
     */
    private String authNm;

    /** 접속 당시 부서명 */
    private String deptNm;

    /** 로그인 일시 */
    private OffsetDateTime loginDt;

    /** 로그아웃 일시 (로그아웃하지 않았으면 null) */
    private OffsetDateTime logoutDt;

    /** 접속지 IP */
    private String accessIp;

    /** 로그인결과 (S:성공, F:실패) */
    private String loginRsltCd;

    /** 인증단계 (01:1차 인증, 02:2차 인증) */
    private String vrfcStepCd;

    /** 로그인 실패사유 (성공이면 null) */
    private String failRsn;

    public Long getAccessHistId() {
        return accessHistId;
    }

    public void setAccessHistId(Long accessHistId) {
        this.accessHistId = accessHistId;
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

    public String getAuthCd() {
        return authCd;
    }

    public void setAuthCd(String authCd) {
        this.authCd = authCd;
    }

    public String getAuthNm() {
        return authNm;
    }

    public void setAuthNm(String authNm) {
        this.authNm = authNm;
    }

    public String getDeptNm() {
        return deptNm;
    }

    public void setDeptNm(String deptNm) {
        this.deptNm = deptNm;
    }

    public OffsetDateTime getLoginDt() {
        return loginDt;
    }

    public void setLoginDt(OffsetDateTime loginDt) {
        this.loginDt = loginDt;
    }

    public OffsetDateTime getLogoutDt() {
        return logoutDt;
    }

    public void setLogoutDt(OffsetDateTime logoutDt) {
        this.logoutDt = logoutDt;
    }

    public String getAccessIp() {
        return accessIp;
    }

    public void setAccessIp(String accessIp) {
        this.accessIp = accessIp;
    }

    public String getLoginRsltCd() {
        return loginRsltCd;
    }

    public void setLoginRsltCd(String loginRsltCd) {
        this.loginRsltCd = loginRsltCd;
    }

    public String getVrfcStepCd() {
        return vrfcStepCd;
    }

    public void setVrfcStepCd(String vrfcStepCd) {
        this.vrfcStepCd = vrfcStepCd;
    }

    public String getFailRsn() {
        return failRsn;
    }

    public void setFailRsn(String failRsn) {
        this.failRsn = failRsn;
    }
}
