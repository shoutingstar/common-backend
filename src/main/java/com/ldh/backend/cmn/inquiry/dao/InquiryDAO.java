package com.ldh.backend.cmn.inquiry.dao;

import java.util.List;
import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.cmn.inquiry.vo.InquiryVO;

/** 문의 DAO. SQL 은 mapper/InquiryDAO.xml */
@Mapper
public interface InquiryDAO {

    /** 내 문의 한 쪽. 최근 것부터. */
    List<InquiryVO> selectMyList(@Param("userId") Long userId, @Param("offset") long offset,
            @Param("limit") int limit);

    long countMyList(@Param("userId") Long userId);

    /** 관리 화면용 한 쪽. 답변을 기다리는 것부터, 그 안에서는 최근 것부터. */
    List<InquiryVO> selectList(@Param("prcsSttsCd") String prcsSttsCd, @Param("pattern") String pattern,
            @Param("offset") long offset, @Param("limit") int limit);

    long countList(@Param("prcsSttsCd") String prcsSttsCd, @Param("pattern") String pattern);

    Optional<InquiryVO> selectById(@Param("inqryId") Long inqryId);

    void insert(InquiryVO inquiry);

    /** 답변을 기다리는 문의만 고친다. 그 사이 답변이 달렸으면 0. */
    int updateWaiting(InquiryVO inquiry);

    /** 답변을 기다리는 문의만 지운다. 그 사이 답변이 달렸으면 0. */
    int deleteWaiting(@Param("inqryId") Long inqryId);

    /** 처리상태가 seenSttsCd 그대로일 때만 답변을 적는다. 그 사이 바뀌었으면 0. */
    int updateAnswer(@Param("inqryId") Long inqryId, @Param("answerCn") String answerCn,
            @Param("answerUserId") Long answerUserId, @Param("seenSttsCd") String seenSttsCd);
}
