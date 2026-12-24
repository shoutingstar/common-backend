package com.ldh.backend.cmn.workhist.dao;

import java.time.OffsetDateTime;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.cmn.workhist.vo.UserWorkHistVO;

/** cmn_user_work_hist 테이블 접근. SQL 은 resources/mapper/UserWorkHistDAO.xml 에 있다. */
@Mapper
public interface UserWorkHistDAO {

    void insert(UserWorkHistVO hist);

    /** 조건에 맞는 이력 목록. limit 이 null 이면 페이징 없이 전부 준다 (엑셀 다운로드용). */
    List<UserWorkHistVO> selectList(@Param("fromDt") OffsetDateTime fromDt,
            @Param("toDt") OffsetDateTime toDt,
            @Param("authCd") String authCd,
            @Param("offset") Integer offset,
            @Param("limit") Integer limit);

    /** 조건에 맞는 이력 건수. */
    long countList(@Param("fromDt") OffsetDateTime fromDt,
            @Param("toDt") OffsetDateTime toDt,
            @Param("authCd") String authCd);
}
