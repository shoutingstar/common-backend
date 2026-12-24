package com.ldh.backend.cmn.accesshist.dao;

import java.time.OffsetDateTime;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.cmn.accesshist.util.AccessStatsUnit;
import com.ldh.backend.cmn.accesshist.vo.AccessStatsVO;
import com.ldh.backend.cmn.accesshist.vo.PageStatsVO;

/** 접속통계 조회. 따로 쌓지 않고 로그인·페이지 접속이력을 그때그때 센다. SQL 은 mapper/AccessStatsDAO.xml */
@Mapper
public interface AccessStatsDAO {

    /** 구간별 로그인 통계. 기록이 없는 구간은 나오지 않는다. */
    List<AccessStatsVO> selectLoginStats(@Param("unit") AccessStatsUnit unit,
            @Param("fromDt") OffsetDateTime fromDt, @Param("toDt") OffsetDateTime toDt);

    /** 기간 전체의 로그인 통계 한 줄. */
    AccessStatsVO selectLoginTotal(@Param("fromDt") OffsetDateTime fromDt, @Param("toDt") OffsetDateTime toDt);

    /** 화면별 이용 통계. 많이 연 화면이 먼저 온다. */
    List<PageStatsVO> selectPageStats(@Param("fromDt") OffsetDateTime fromDt, @Param("toDt") OffsetDateTime toDt);
}
