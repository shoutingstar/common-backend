package com.ldh.backend.cmn.dept.dao;

import java.util.List;
import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.cmn.dept.vo.DeptVO;

/** cmn_dept 테이블 접근. */
@Mapper
public interface DeptDAO {

    /** 정렬순서·이름 차례로 전체 조회. 소속 인원수도 함께 센다. */
    List<DeptVO> selectAll();

    Optional<DeptVO> selectById(@Param("deptId") Long deptId);

    /** 부서코드 중복 확인. 수정일 때는 자기 자신을 빼고 센다. */
    int countByDeptCd(@Param("deptCd") String deptCd, @Param("exceptDeptId") Long exceptDeptId);

    /** 이 부서에 속한 사용자 수. 0 이어야 지울 수 있다. */
    int countUsers(@Param("deptId") Long deptId);

    void insert(DeptVO dept);

    int update(DeptVO dept);

    int delete(@Param("deptId") Long deptId);
}
