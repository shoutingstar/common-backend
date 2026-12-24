package com.ldh.backend.cmn.bbs.dao;

import java.util.List;
import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.cmn.bbs.vo.BbsFileVO;
import com.ldh.backend.cmn.bbs.vo.BbsVO;

/** 게시글과 첨부파일 DAO. SQL 은 mapper/BbsDAO.xml */
@Mapper
public interface BbsDAO {

    /** 고정한 글이 먼저 오고 그다음은 새 글부터다. 내용은 담지 않는다. */
    List<BbsVO> selectList(@Param("bbsSeCd") String bbsSeCd, @Param("pattern") String pattern,
            @Param("offset") long offset, @Param("limit") int limit);

    long countList(@Param("bbsSeCd") String bbsSeCd, @Param("pattern") String pattern);

    Optional<BbsVO> selectById(@Param("bbsSeCd") String bbsSeCd, @Param("bbsId") Long bbsId);

    /** 고치거나 지우는 동안 다른 요청이 같은 글을 건드리지 못하게 잠근다. */
    Optional<Long> lock(@Param("bbsId") Long bbsId);

    void insert(BbsVO bbs);

    void update(BbsVO bbs);

    void updateInqireCo(@Param("bbsId") Long bbsId);

    void delete(@Param("bbsId") Long bbsId);

    List<BbsFileVO> selectFiles(@Param("bbsId") Long bbsId);

    void insertFile(BbsFileVO file);

    void deleteFile(@Param("fileId") Long fileId);

    void deleteFiles(@Param("bbsId") Long bbsId);
}
