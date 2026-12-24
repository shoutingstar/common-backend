package com.ldh.backend.cmn.stplat.dao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.cmn.stplat.vo.StplatVO;

/**
 * 약관 DAO. 한 줄이 약관의 버전 하나다. SQL 은 mapper/StplatDAO.xml
 * 조회한 frstStplatId 는 첫 버전에서도 비지 않는다. 자기 번호가 들어온다.
 */
@Mapper
public interface StplatDAO {

    /** 모든 버전. 같은 약관끼리 모여 있고 새 버전이 먼저 온다. 내용은 담지 않는다. */
    List<StplatVO> selectList();

    /** 오늘 시행 중인 버전. 약관마다 하나씩이고 필수 약관이 먼저 온다. */
    List<StplatVO> selectCurrent(@Param("today") LocalDate today);

    Optional<StplatVO> selectById(@Param("stplatId") Long stplatId);

    /** 약관 하나의 모든 버전을 잠그고 새 버전부터 돌려준다. 내용은 담지 않는다. */
    List<StplatVO> selectVersionsForUpdate(@Param("frstStplatId") Long frstStplatId);

    /** 이름이 같은 다른 약관의 수. 새 약관이면 frstStplatId 를 null 로 준다. */
    int countSameName(@Param("stplatNm") String stplatNm, @Param("frstStplatId") Long frstStplatId);

    void insert(StplatVO stplat);

    void update(StplatVO stplat);

    /** 사용여부는 약관 단위다. 모든 버전을 함께 바꾼다. */
    void updateUseYn(@Param("frstStplatId") Long frstStplatId, @Param("useYn") String useYn);

    void delete(@Param("stplatId") Long stplatId);
}
