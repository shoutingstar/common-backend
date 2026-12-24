package com.ldh.backend.cmn.code.dao;

import java.util.List;
import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.cmn.code.vo.CodeDetailVO;
import com.ldh.backend.cmn.code.vo.CodeVO;

/** 공통코드와 상세코드 DAO. SQL 은 mapper/CodeDAO.xml */
@Mapper
public interface CodeDAO {

    List<CodeVO> selectAll();

    Optional<CodeVO> selectById(@Param("codeId") String codeId);

    void insert(CodeVO code);

    void update(CodeVO code);

    void delete(@Param("codeId") String codeId);

    /** 모든 상세코드. 정렬순서대로다. */
    List<CodeDetailVO> selectAllDetails();

    List<CodeDetailVO> selectDetails(@Param("codeId") String codeId);

    Optional<CodeDetailVO> selectDetail(@Param("codeId") String codeId, @Param("dtlCd") String dtlCd);

    void insertDetail(CodeDetailVO detail);

    void updateDetail(CodeDetailVO detail);

    void deleteDetail(@Param("codeId") String codeId, @Param("dtlCd") String dtlCd);
}
