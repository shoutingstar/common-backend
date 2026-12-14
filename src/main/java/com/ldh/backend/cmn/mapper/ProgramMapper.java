package com.ldh.backend.cmn.mapper;

import java.util.List;
import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.cmn.vo.ProgramVO;

/** SQL 은 resources/mapper/ProgramMapper.xml 에 있다. */
@Mapper
public interface ProgramMapper {

    List<ProgramVO> selectAll();

    Optional<ProgramVO> selectById(@Param("programId") Long programId);

    /** URL 중복 확인. 수정 시에는 자기 자신을 제외한다. */
    int countByUrl(@Param("programUrl") String programUrl, @Param("exceptId") Long exceptId);

    /** 이 프로그램을 쓰는 메뉴 개수. 삭제 전에 확인한다. */
    int countMenuUsing(@Param("programId") Long programId);

    void insert(ProgramVO program);

    int update(ProgramVO program);

    int delete(@Param("programId") Long programId);
}
