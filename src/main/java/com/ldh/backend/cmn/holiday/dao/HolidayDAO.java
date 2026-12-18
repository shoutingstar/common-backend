package com.ldh.backend.cmn.holiday.dao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.cmn.holiday.vo.HolidayVO;

/** SQL 은 resources/mapper/HolidayDAO.xml 에 있다. */
@Mapper
public interface HolidayDAO {

    /** 기간 안의 사용 중인 휴일을 날짜순으로 조회한다 (달력용). */
    List<HolidayVO> selectByPeriod(@Param("from") LocalDate from, @Param("to") LocalDate to);

    /** 기간 안의 휴일을 미사용까지 포함해 조회한다 (관리 화면용). */
    List<HolidayVO> selectAllByPeriod(@Param("from") LocalDate from, @Param("to") LocalDate to);

    Optional<HolidayVO> selectById(@Param("hldyId") Long hldyId);

    /** 같은 날 같은 이름의 휴일이 이미 있는지. 수정할 때는 자기 자신을 뺀다. */
    int countSameDay(@Param("hldyDe") LocalDate hldyDe,
            @Param("hldyNm") String hldyNm,
            @Param("exceptId") Long exceptId);

    void insert(HolidayVO holiday);

    int update(HolidayVO holiday);

    int delete(@Param("hldyId") Long hldyId);
}
