package com.ldh.backend.cmn.workhist.vo;

import java.io.Serializable;
import java.time.OffsetDateTime;

/** 사용자·관리자 업무 이력에 똑같이 있는 값. */
public abstract class WorkHistVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 활동 일시 */
    private OffsetDateTime actvDt;

    /** 활동 당시 메뉴 경로 (메뉴에 없는 화면이면 null) */
    private String menuNm;

    /** 활동 당시 페이지명 */
    private String pageNm;

    /** 활동정보구분. WorkHistCode 의 INFO_ 값 */
    private String infoSeCd;

    /** 업무유형. WorkHistCode 의 TYPE_ 값 */
    private String workTypeCd;

    /** 업무내용 */
    private String workCn;

    /** 활동한 사용자 일련번호 */
    private Long userId;

    /** 활동 당시 권한코드 */
    private String authCd;

    /** 권한명. cmn_authority 를 조인해 읽는다 */
    private String authNm;

    /** 활동한 사용자 아이디 */
    private String loginId;

    /** 활동 당시 사용자명 */
    private String userNm;

    /** 활동 당시 부서명 */
    private String deptNm;

    /** 접속지 IP */
    private String accessIp;

    public OffsetDateTime getActvDt() {
        return actvDt;
    }

    public void setActvDt(OffsetDateTime actvDt) {
        this.actvDt = actvDt;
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

    public String getInfoSeCd() {
        return infoSeCd;
    }

    public void setInfoSeCd(String infoSeCd) {
        this.infoSeCd = infoSeCd;
    }

    public String getWorkTypeCd() {
        return workTypeCd;
    }

    public void setWorkTypeCd(String workTypeCd) {
        this.workTypeCd = workTypeCd;
    }

    public String getWorkCn() {
        return workCn;
    }

    public void setWorkCn(String workCn) {
        this.workCn = workCn;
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
}
