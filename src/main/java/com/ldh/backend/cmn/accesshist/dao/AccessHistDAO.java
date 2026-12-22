package com.ldh.backend.cmn.accesshist.dao;

import java.time.OffsetDateTime;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.cmn.accesshist.vo.AccessHistVO;

/** cmn_access_hist 테이블 접근. */
@Mapper
public interface AccessHistDAO {

    void insert(AccessHistVO hist);

    /**
     * 로그아웃 일시를 찍는다.
     * 이 사용자의 성공 이력 중 아직 로그아웃하지 않은 가장 최근 한 건에만 찍는다.
     * 같은 사람이 여러 자리에서 로그인해 있으면 가장 최근 것부터 닫힌다.
     */
    int updateLogoutDt(@Param("userId") Long userId);

    /**
     * 조건에 맞는 이력 목록.
     * limit 이 null 이면 페이징 없이 전부 준다 (엑셀 다운로드용).
     */
    List<AccessHistVO> selectList(@Param("fromDt") OffsetDateTime fromDt,
            @Param("toDt") OffsetDateTime toDt,
            @Param("authCd") String authCd,
            @Param("loginRsltCd") String loginRsltCd,
            @Param("offset") Integer offset,
            @Param("limit") Integer limit);

    /** 조건에 맞는 이력 건수. */
    long countList(@Param("fromDt") OffsetDateTime fromDt,
            @Param("toDt") OffsetDateTime toDt,
            @Param("authCd") String authCd,
            @Param("loginRsltCd") String loginRsltCd);
}
