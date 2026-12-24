package com.ldh.backend.cmn.administcode.dao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.cmn.administcode.vo.AdministCodeVO;

/** 행정코드 DAO. SQL 은 mapper/AdministCodeDAO.xml */
@Mapper
public interface AdministCodeDAO {

    List<AdministCodeVO> selectList(@Param("zoneSeCd") String zoneSeCd,
            @Param("namePattern") String namePattern, @Param("codePattern") String codePattern,
            @Param("useYn") String useYn, @Param("offset") int offset, @Param("limit") int limit);

    long countList(@Param("zoneSeCd") String zoneSeCd,
            @Param("namePattern") String namePattern, @Param("codePattern") String codePattern,
            @Param("useYn") String useYn);

    Optional<AdministCodeVO> selectById(@Param("administCodeId") Long administCodeId);

    /** 동기화에서 비교할 한 구분의 전체. */
    List<AdministCodeVO> selectAllBySe(@Param("zoneSeCd") String zoneSeCd);

    int countByZoneCd(@Param("zoneSeCd") String zoneSeCd, @Param("zoneCd") String zoneCd);

    /** 이 코드를 상위로 둔 코드 수. 행정동은 상위를 법정동에서 고를 수 있어 함께 센다. */
    int countChildren(@Param("zoneSeCd") String zoneSeCd, @Param("zoneCd") String zoneCd);

    void insert(AdministCodeVO administCode);

    /** 여러 건을 한 문장으로 넣는다. */
    void insertAll(@Param("list") List<AdministCodeVO> list);

    /** 구분과 코드는 바꾸지 않는다. */
    int update(AdministCodeVO administCode);

    /** 폐지로 바꾼다. 폐지일을 찍고 사용여부를 N 으로 둔다. */
    int updateAbolished(@Param("ids") List<Long> ids, @Param("ablDe") LocalDate ablDe);

    int delete(@Param("administCodeId") Long administCodeId);
}
