package com.ldh.backend.cmn.user.vo;

import java.io.Serializable;
import java.time.OffsetDateTime;

/** cmn_user 테이블에 대응하는 VO. */
public class UserVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 사용자 일련번호 */
    private Long userId;
    /** 로그인 ID */
    private String loginId;
    /** 사용자명 */
    private String userNm;
    /** 비밀번호 (BCrypt 해시) */
    private String password;
    /** 이메일 */
    private String email;
    /** 권한 코드 */
    private String authCd;
    /** 사용여부 (Y/N) */
    private String useYn;
    /** 로그인 실패 횟수 */
    private int loginFailCnt;
    /** 최종 로그인 일시 */
    private OffsetDateTime lastLoginDt;
    /** 등록일시 */
    private OffsetDateTime regDt;
    /** 수정일시 */
    private OffsetDateTime updDt;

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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAuthCd() {
        return authCd;
    }

    public void setAuthCd(String authCd) {
        this.authCd = authCd;
    }

    public String getUseYn() {
        return useYn;
    }

    public void setUseYn(String useYn) {
        this.useYn = useYn;
    }

    public int getLoginFailCnt() {
        return loginFailCnt;
    }

    public void setLoginFailCnt(int loginFailCnt) {
        this.loginFailCnt = loginFailCnt;
    }

    public OffsetDateTime getLastLoginDt() {
        return lastLoginDt;
    }

    public void setLastLoginDt(OffsetDateTime lastLoginDt) {
        this.lastLoginDt = lastLoginDt;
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

    /** 사용 중인 계정인지. */
    public boolean isActive() {
        return "Y".equals(useYn);
    }
}
