package com.ldh.backend.cmn.user.vo;

import java.io.Serializable;
import java.time.OffsetDateTime;

import com.ldh.backend.cmn.user.util.AccountStatusCode;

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

    /** 소속 부서 일련번호 (미지정이면 null) */
    private Long deptId;

    /** 소속 부서명. cmn_dept 를 조인해 읽기만 한다. cmn_user 에는 없는 칸이다. */
    private String deptNm;
    /** 휴대전화번호 */
    private String mobileNo;
    /** 집전화번호 */
    private String telNo;
    /** 우편번호 */
    private String zipCd;
    /** 주소 */
    private String addr;
    /** 상세주소 */
    private String addrDetail;
    /** 이메일 인증여부 (Y/N) */
    private String emailVrfcYn;
    /** 필수정보 수집·이용 동의 일시 */
    private OffsetDateTime agreeDt;

    /** 프로필 사진 경로 (업로드 루트 기준 상대경로). */
    private String proflImgPath;
    /** 사용여부 (Y/N) */
    private String useYn;

    /** 권한명. cmn_authority 를 조인해 읽기만 한다. */
    private String authNm;

    /** 직위 일련번호. 지정하지 않았으면 null */
    private Long jbpsId;

    /** 직위명. cmn_jbps 를 조인해 읽기만 한다. */
    private String jbpsNm;

    /** 업무권한 일련번호. 없으면 null */
    private Long workAuthId;

    /** 업무권한명. cmn_work_authority 를 조인해 읽기만 한다. */
    private String workAuthNm;

    /** 담당 업무 */
    private String chrgWork;

    /** 계정상태코드 (AccountStatusCode) */
    private String acntSttsCd;

    /** 계정상태 변경일시. 바뀐 적이 없으면 null */
    private OffsetDateTime sttsChgDt;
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

    public String getMobileNo() {
        return mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    public String getTelNo() {
        return telNo;
    }

    public void setTelNo(String telNo) {
        this.telNo = telNo;
    }

    public String getZipCd() {
        return zipCd;
    }

    public void setZipCd(String zipCd) {
        this.zipCd = zipCd;
    }

    public String getAddr() {
        return addr;
    }

    public void setAddr(String addr) {
        this.addr = addr;
    }

    public String getAddrDetail() {
        return addrDetail;
    }

    public void setAddrDetail(String addrDetail) {
        this.addrDetail = addrDetail;
    }

    public String getEmailVrfcYn() {
        return emailVrfcYn;
    }

    public void setEmailVrfcYn(String emailVrfcYn) {
        this.emailVrfcYn = emailVrfcYn;
    }

    public OffsetDateTime getAgreeDt() {
        return agreeDt;
    }

    public void setAgreeDt(OffsetDateTime agreeDt) {
        this.agreeDt = agreeDt;
    }

    public String getProflImgPath() {
        return proflImgPath;
    }

    public void setProflImgPath(String proflImgPath) {
        this.proflImgPath = proflImgPath;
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

    /** 로그인할 수 있는 계정인지. 계정상태가 정상일 때만 그렇다. */
    public boolean isActive() {
        return AccountStatusCode.NORMAL.equals(acntSttsCd);
    }

    public Long getWorkAuthId() {
        return workAuthId;
    }

    public void setWorkAuthId(Long workAuthId) {
        this.workAuthId = workAuthId;
    }

    public String getWorkAuthNm() {
        return workAuthNm;
    }

    public void setWorkAuthNm(String workAuthNm) {
        this.workAuthNm = workAuthNm;
    }

    public String getChrgWork() {
        return chrgWork;
    }

    public void setChrgWork(String chrgWork) {
        this.chrgWork = chrgWork;
    }

    public String getAuthNm() {
        return authNm;
    }

    public void setAuthNm(String authNm) {
        this.authNm = authNm;
    }

    public Long getJbpsId() {
        return jbpsId;
    }

    public void setJbpsId(Long jbpsId) {
        this.jbpsId = jbpsId;
    }

    public String getJbpsNm() {
        return jbpsNm;
    }

    public void setJbpsNm(String jbpsNm) {
        this.jbpsNm = jbpsNm;
    }

    public String getAcntSttsCd() {
        return acntSttsCd;
    }

    public void setAcntSttsCd(String acntSttsCd) {
        this.acntSttsCd = acntSttsCd;
    }

    public OffsetDateTime getSttsChgDt() {
        return sttsChgDt;
    }

    public void setSttsChgDt(OffsetDateTime sttsChgDt) {
        this.sttsChgDt = sttsChgDt;
    }

    public Long getDeptId() {
        return deptId;
    }

    public void setDeptId(Long deptId) {
        this.deptId = deptId;
    }

    public String getDeptNm() {
        return deptNm;
    }

    public void setDeptNm(String deptNm) {
        this.deptNm = deptNm;
    }
}
