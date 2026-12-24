package com.ldh.backend.cmn.workhist.vo;

/** cmn_user_work_hist 테이블에 대응하는 VO. */
public class UserWorkHistVO extends WorkHistVO {

    private static final long serialVersionUID = 1L;

    /** 사용자업무이력 일련번호 */
    private Long userWorkHistId;

    public Long getUserWorkHistId() {
        return userWorkHistId;
    }

    public void setUserWorkHistId(Long userWorkHistId) {
        this.userWorkHistId = userWorkHistId;
    }
}
