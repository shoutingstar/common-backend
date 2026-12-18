package com.ldh.backend.cmn.authority.vo;

import java.io.Serializable;
import java.time.OffsetDateTime;

/** cmn_authority 테이블에 대응하는 VO. */
public class AuthorityVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 권한 코드 */
    private String authCd;
    /** 권한명 */
    private String authNm;
    /** 권한 설명 */
    private String authDc;
    /** 사용여부 (Y/N) */
    private String useYn;
    /** 등록일시 */
    private OffsetDateTime regDt;
    /** 수정일시 */
    private OffsetDateTime updDt;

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

    public String getAuthDc() {
        return authDc;
    }

    public void setAuthDc(String authDc) {
        this.authDc = authDc;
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
}
