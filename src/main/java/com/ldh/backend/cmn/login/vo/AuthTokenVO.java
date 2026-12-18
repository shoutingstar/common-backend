package com.ldh.backend.cmn.login.vo;

import java.io.Serializable;
import java.time.OffsetDateTime;

/** cmn_auth_token 테이블에 대응하는 VO. */
public class AuthTokenVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 토큰 일련번호 */
    private Long tokenId;
    /** 사용자 일련번호 */
    private Long userId;
    /** 토큰 유형 (REFRESH) */
    private String tokenType;
    /** 토큰 값 */
    private String tokenValue;
    /** 만료일시 */
    private OffsetDateTime expireDt;
    /** 폐기여부 (Y/N) */
    private String revokeYn;
    /** 등록일시 */
    private OffsetDateTime regDt;

    public AuthTokenVO() {
    }

    public AuthTokenVO(Long userId, String tokenValue, OffsetDateTime expireDt) {
        this.userId = userId;
        this.tokenType = "REFRESH";
        this.tokenValue = tokenValue;
        this.expireDt = expireDt;
        this.revokeYn = "N";
    }

    public Long getTokenId() {
        return tokenId;
    }

    public void setTokenId(Long tokenId) {
        this.tokenId = tokenId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public String getTokenValue() {
        return tokenValue;
    }

    public void setTokenValue(String tokenValue) {
        this.tokenValue = tokenValue;
    }

    public OffsetDateTime getExpireDt() {
        return expireDt;
    }

    public void setExpireDt(OffsetDateTime expireDt) {
        this.expireDt = expireDt;
    }

    public String getRevokeYn() {
        return revokeYn;
    }

    public void setRevokeYn(String revokeYn) {
        this.revokeYn = revokeYn;
    }

    public OffsetDateTime getRegDt() {
        return regDt;
    }

    public void setRegDt(OffsetDateTime regDt) {
        this.regDt = regDt;
    }
}
