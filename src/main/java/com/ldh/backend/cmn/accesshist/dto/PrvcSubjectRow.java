package com.ldh.backend.cmn.accesshist.dto;

import java.util.List;

/** 이력 한 줄에 누구의 개인정보가 들어 있는지. 이력을 조회·다운로드한 기록에 대상자로 적는다. */
public interface PrvcSubjectRow {

    /** PrvcSubject.label 모양의 목록. 실제 사용자가 아닌 줄은 null 이 섞일 수 있다. */
    List<String> prvcSubjects();
}
