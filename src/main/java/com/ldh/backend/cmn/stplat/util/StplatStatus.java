package com.ldh.backend.cmn.stplat.util;

/** 약관 버전이 지금 쓰이는지. 사용여부와 시행일로 정해지므로 저장하지 않고 그때그때 구한다. */
public enum StplatStatus {

    CURRENT("시행 중"),
    SCHEDULED("시행 예정"),
    PAST("지난 버전"),
    OFF("사용 중지");

    private final String label;

    StplatStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
