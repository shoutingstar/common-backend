package com.ldh.backend.cmn.login.dao;

import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.cmn.login.vo.EmailAuthVO;

/** SQL 은 resources/mapper/EmailAuthDAO.xml 에 있다. */
@Mapper
public interface EmailAuthDAO {

    void insert(EmailAuthVO emailAuth);

    /** 해당 이메일의 가장 최근 인증 건. */
    Optional<EmailAuthVO> selectLatestByEmail(@Param("email") String email);

    /** 인증 성공 처리. */
    int updateVerified(@Param("emailAuthId") Long emailAuthId);

    /** 입력 시도 횟수를 하나 올린다. */
    int updateTryCnt(@Param("emailAuthId") Long emailAuthId);

    /** 이 이메일이 인증을 마친 상태인지 (만료 전 + 인증완료). */
    int countVerified(@Param("email") String email);

    /** 같은 이메일로 아직 살아 있는 인증 건을 모두 만료시킨다. */
    int expireByEmail(@Param("email") String email);
}
