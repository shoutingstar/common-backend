package com.ldh.backend.cmn.accesshist.vo;

/** 페이지 접속이력을 화면별로 센 값. */
public class PageStatsVO {

    private String pageUrl;
    private String pageNm;
    private String menuNm;
    private long accessCnt;
    private long userCnt;
    private long denyCnt;

    public String getPageUrl() {
        return pageUrl;
    }

    public void setPageUrl(String pageUrl) {
        this.pageUrl = pageUrl;
    }

    public String getPageNm() {
        return pageNm;
    }

    public void setPageNm(String pageNm) {
        this.pageNm = pageNm;
    }

    public String getMenuNm() {
        return menuNm;
    }

    public void setMenuNm(String menuNm) {
        this.menuNm = menuNm;
    }

    public long getAccessCnt() {
        return accessCnt;
    }

    public void setAccessCnt(long accessCnt) {
        this.accessCnt = accessCnt;
    }

    public long getUserCnt() {
        return userCnt;
    }

    public void setUserCnt(long userCnt) {
        this.userCnt = userCnt;
    }

    public long getDenyCnt() {
        return denyCnt;
    }

    public void setDenyCnt(long denyCnt) {
        this.denyCnt = denyCnt;
    }
}
