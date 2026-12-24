package com.ldh.backend.cmn.authhist.dao;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.cmn.authhist.vo.UseAplyHistVO;

/** cmn_use_aply_hist 테이블 접근. SQL 은 resources/mapper/UseAplyHistDAO.xml 에 있다. */
@Mapper
public interface UseAplyHistDAO {

    void insert(UseAplyHistVO hist);

    Optional<UseAplyHistVO> selectById(@Param("useAplyHistId") Long useAplyHistId);

    /** 승인·반려 결과를 채운다. 아직 대기 중인 신청만 바뀐다. 이미 처리됐으면 0 을 돌려준다. */
    int updateAprvRslt(UseAplyHistVO hist);

    /** 조건에 맞는 이력 목록. limit 이 null 이면 페이징 없이 전부 준다 (엑셀 다운로드용). */
    List<UseAplyHistVO> selectList(@Param("fromDt") OffsetDateTime fromDt,
            @Param("toDt") OffsetDateTime toDt,
            @Param("authCd") String authCd,
            @Param("aprvRsltCd") String aprvRsltCd,
            @Param("offset") Integer offset,
            @Param("limit") Integer limit);

    /** 조건에 맞는 이력 건수. */
    long countList(@Param("fromDt") OffsetDateTime fromDt,
            @Param("toDt") OffsetDateTime toDt,
            @Param("authCd") String authCd,
            @Param("aprvRsltCd") String aprvRsltCd);
}
