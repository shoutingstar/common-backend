package com.ldh.backend.cmn.accesshist.vo;

import java.io.Serializable;
import java.time.OffsetDateTime;

/** cmn_prvc_access_hist 테이블에 대응하는 VO. */
public class PrvcAccessHistVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 개인정보접속이력 일련번호 */
    private Long prvcAccessHistId;

    /** 접속 일시 */
    private OffsetDateTime accessDt;

    /** 접속 당시 메뉴 경로 (메뉴에 없는 화면이면 null) */
    private String menuNm;

    /** 접속 당시 페이지명 */
    private String pageNm;

    /** 접속결과 (S:성공, F:실패) */
    private String accessRsltCd;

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

    /** 처리유형 (R:조회, U:수정, D:다운로드) */
    private String prcsTypeCd;

    /** 처리건수 */
    private Integer prcsCnt;

    /** 처리 대상자. PrvcSubject 가 정한 모양(한 줄에 한 명)이고, 모르면 null */
    private String trgtInfo;

    /** 처리결과 (S:성공, F:실패) */
    private String prcsRsltCd;

    /** 접속·처리 실패사유 (성공이면 null) */
    private String failRsn;

    public Long getPrvcAccessHistId() {
        return prvcAccessHistId;
    }

    public void setPrvcAccessHistId(Long prvcAccessHistId) {
        this.prvcAccessHistId = prvcAccessHistId;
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

    public String getAccessRsltCd() {
        return accessRsltCd;
    }

    public void setAccessRsltCd(String accessRsltCd) {
        this.accessRsltCd = accessRsltCd;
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

    public String getPrcsTypeCd() {
        return prcsTypeCd;
    }

    public void setPrcsTypeCd(String prcsTypeCd) {
        this.prcsTypeCd = prcsTypeCd;
    }

    public Integer getPrcsCnt() {
        return prcsCnt;
    }

    public void setPrcsCnt(Integer prcsCnt) {
        this.prcsCnt = prcsCnt;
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
