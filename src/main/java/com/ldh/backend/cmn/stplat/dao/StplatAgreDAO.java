package com.ldh.backend.cmn.stplat.dao;

import java.time.OffsetDateTime;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.cmn.stplat.vo.StplatAgreVO;

/** 약관 동의 기록 DAO. 쌓기만 하고 고치거나 지우지 않는다. SQL 은 mapper/StplatAgreDAO.xml */
@Mapper
public interface StplatAgreDAO {

    void insert(StplatAgreVO agre);

    /** 한 사람이 대답한 약관 버전들. 한 번이라도 동의했으면 agreYn 이 Y 다. */
    List<StplatAgreVO> selectAnswers(@Param("userId") Long userId);

    List<StplatAgreVO> selectList(@Param("fromDt") OffsetDateTime fromDt, @Param("toDt") OffsetDateTime toDt,
            @Param("frstStplatId") Long frstStplatId, @Param("pattern") String pattern,
            @Param("offset") int offset, @Param("limit") int limit);

    long countList(@Param("fromDt") OffsetDateTime fromDt, @Param("toDt") OffsetDateTime toDt,
            @Param("frstStplatId") Long frstStplatId, @Param("pattern") String pattern);
}
