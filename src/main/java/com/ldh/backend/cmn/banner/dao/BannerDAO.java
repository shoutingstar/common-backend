package com.ldh.backend.cmn.banner.dao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.cmn.banner.vo.BannerVO;

/** 배너 DAO. SQL 은 mapper/BannerDAO.xml */
@Mapper
public interface BannerDAO {

    /** 관리 화면용. 꺼 둔 것과 기간이 지난 것까지 모두. */
    List<BannerVO> selectAll();

    /** 메인화면용. 사용 중이고 오늘이 게시기간 안인 것만. */
    List<BannerVO> selectShowing(@Param("today") LocalDate today);

    Optional<BannerVO> selectById(@Param("bannerId") Long bannerId);

    void insert(BannerVO banner);

    int update(BannerVO banner);

    int delete(@Param("bannerId") Long bannerId);
}
