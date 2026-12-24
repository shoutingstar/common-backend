package com.ldh.backend.cmn.accesshist.vo;

import java.io.Serializable;
import java.time.OffsetDateTime;

/** cmn_page_access_hist 테이블에 대응하는 VO. */
public class PageAccessHistVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 페이지접속이력 일련번호 */
    private Long pageAccessHistId;

    /** 접속 일시 */
    private OffsetDateTime accessDt;

    /** 접속 당시 메뉴 경로 (메뉴에 없는 화면이면 null) */
    private String menuNm;

    /** 접속 당시 페이지명 */
    private String pageNm;

    /** 페이지 URL */
    private String pageUrl;

    /** 접속자 사용자 일련번호 */
    private Long userId;

    /** 접속 당시 권한코드 */
    private String authCd;

    /** 권한명. cmn_authority 를 조인해 읽는다 */
    private String authNm;

    /** 접속자 아이디 */
    private String loginId;

    /** 접속 당시 사용자명 */
    private String userNm;

    /** 접속 당시 부서명 */
    private String deptNm;

    /** 접속지 IP */
    private String accessIp;

    /** 접속결과 (S:성공, F:실패) */
    private String accessRsltCd;

    /** 접속 실패사유 (성공이면 null) */
    private String failRsn;

    public Long getPageAccessHistId() {
        return pageAccessHistId;
    }

    public void setPageAccessHistId(Long pageAccessHistId) {
        this.pageAccessHistId = pageAccessHistId;
    }

    public OffsetDateTime getAccessDt() {
        return accessDt;
    }

    public void setAccessDt(OffsetDateTime accessDt) {
        this.accessDt = accessDt;
    }

    public String getMenuNm() {
        return menuNm;
    }

    public void setMenuNm(String menuNm) {
        this.menuNm = menuNm;
    }

    public String getPageNm() {
        return pageNm;
    }

    public void setPageNm(String pageNm) {
        this.pageNm = pageNm;
    }

    public String getPageUrl() {
        return pageUrl;
    }

    public void setPageUrl(String pageUrl) {
        this.pageUrl = pageUrl;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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

    public String getAccessIp() {
        return accessIp;
    }

    public void setAccessIp(String accessIp) {
        this.accessIp = accessIp;
    }

    public String getAccessRsltCd() {
        return accessRsltCd;
    }

    public void setAccessRsltCd(String accessRsltCd) {
        this.accessRsltCd = accessRsltCd;
    }

    public String getFailRsn() {
        return failRsn;
    }

    public void setFailRsn(String failRsn) {
        this.failRsn = failRsn;
    }
}
