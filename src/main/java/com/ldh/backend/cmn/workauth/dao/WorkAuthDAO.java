package com.ldh.backend.cmn.workauth.dao;

import java.util.List;
import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.cmn.workauth.vo.WorkAuthVO;

/** cmn_work_authority 테이블 접근. */
@Mapper
public interface WorkAuthDAO {

    /** 정렬순서·이름 차례로 전체 조회. 사용 인원수도 함께 센다. */
    List<WorkAuthVO> selectAll();

    Optional<WorkAuthVO> selectById(@Param("workAuthId") Long workAuthId);

    /** 업무권한코드 중복 확인. 수정일 때는 자기 자신을 빼고 센다. */
    int countByWorkAuthCd(@Param("workAuthCd") String workAuthCd, @Param("exceptWorkAuthId") Long exceptWorkAuthId);

    /** 이 업무권한을 쓰는 사용자 수. 0 이어야 지울 수 있다. */
    int countUsers(@Param("workAuthId") Long workAuthId);

    void insert(WorkAuthVO workAuth);

    int update(WorkAuthVO workAuth);

    int delete(@Param("workAuthId") Long workAuthId);
}
