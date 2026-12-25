package com.ldh.backend.cmn.bbs.util;

/**
 * 게시판구분코드 (cmn_bbs.bbs_se_cd)와 공지유형코드 (cmn_bbs.ntc_ty_cd).
 * 코드값의 뜻은 여기서 정하고, 이름은 공통코드(BBS_SE, NTC_TY)에 있다.
 * 화면 제목에 나오는 게시판 이름은 코드 이름이 아니라 메뉴 이름을 따른다.
 */
public final class BbsCode {

    /** 공지사항. 관리자만 쓴다. */
    public static final String SE_NOTICE = "01";
    /** 자유게시판. 로그인한 사용자라면 누구나 쓴다. */
    public static final String SE_FREE = "02";

    /** 일반 공지. */
    public static final String TY_NORMAL = "01";
    /** 긴급 공지. 메인화면 팝업에서 먼저 뜬다. */
    public static final String TY_URGENT = "02";

    private BbsCode() {
    }
}
