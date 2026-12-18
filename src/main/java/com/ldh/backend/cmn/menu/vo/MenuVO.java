package com.ldh.backend.cmn.menu.vo;

import java.io.Serializable;
import java.time.OffsetDateTime;

/** cmn_menu 테이블에 대응하는 VO. */
public class MenuVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 메뉴 일련번호 */
    private Long menuId;
    /** 상위 메뉴 일련번호 */
    private Long upperMenuId;
    /** 프로그램 일련번호 */
    private Long programId;
    /** 메뉴명 */
    private String menuNm;
    /** 메뉴 정렬순서 */
    private int menuOrdr;
    /** 메뉴 설명 */
    private String menuDc;
    /** 사용여부 (Y/N) */
    private String useYn;
    /** 등록일시 */
    private OffsetDateTime regDt;
    /** 수정일시 */
    private OffsetDateTime updDt;

    /** 조인해서 가져오는 프로그램 URL (cmn_menu 컬럼은 아니다) */
    private String programUrl;
    /** 조인해서 가져오는 프로그램명 (cmn_menu 컬럼은 아니다) */
    private String programNm;

    public Long getMenuId() {
        return menuId;
    }

    public void setMenuId(Long menuId) {
        this.menuId = menuId;
    }

    public Long getUpperMenuId() {
        return upperMenuId;
    }

    public void setUpperMenuId(Long upperMenuId) {
        this.upperMenuId = upperMenuId;
    }

    public Long getProgramId() {
        return programId;
    }

    public void setProgramId(Long programId) {
        this.programId = programId;
    }

    public String getMenuNm() {
        return menuNm;
    }

    public void setMenuNm(String menuNm) {
        this.menuNm = menuNm;
    }

    public int getMenuOrdr() {
        return menuOrdr;
    }

    public void setMenuOrdr(int menuOrdr) {
        this.menuOrdr = menuOrdr;
    }

    public String getMenuDc() {
        return menuDc;
    }

    public void setMenuDc(String menuDc) {
        this.menuDc = menuDc;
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

    public String getProgramUrl() {
        return programUrl;
    }

    public void setProgramUrl(String programUrl) {
        this.programUrl = programUrl;
    }

    public String getProgramNm() {
        return programNm;
    }

    public void setProgramNm(String programNm) {
        this.programNm = programNm;
    }
}
