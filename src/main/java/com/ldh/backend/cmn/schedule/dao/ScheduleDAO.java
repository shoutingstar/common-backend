package com.ldh.backend.cmn.schedule.dao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.cmn.schedule.vo.ScheduleVO;

/** SQL 은 resources/mapper/ScheduleDAO.xml 에 있다. */
@Mapper
public interface ScheduleDAO {

    /**
     * 기간에 걸쳐 있는 일정을 조회한다.
     * 내 개인일정과 전사공용일정만 나온다. 남의 개인일정은 SQL 에서부터 빠진다.
     */
    List<ScheduleVO> selectByPeriod(@Param("userId") Long userId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);

    Optional<ScheduleVO> selectById(@Param("schdlId") Long schdlId);

    void insert(ScheduleVO schedule);

    int update(ScheduleVO schedule);

    int delete(@Param("schdlId") Long schdlId);
}
