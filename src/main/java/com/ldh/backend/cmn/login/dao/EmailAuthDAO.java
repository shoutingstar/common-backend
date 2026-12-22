package com.ldh.backend.cmn.login.dao;

import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.cmn.login.vo.EmailAuthVO;

/**
 * SQL 은 resources/mapper/EmailAuthDAO.xml 에 있다.
 *
 * 조회·갱신은 모두 목적(purpose)까지 묶어서 본다.
 * 가입용으로 받은 코드를 비밀번호 재설정에 돌려쓰지 못하게 하려는 것이다.
 */
@Mapper
public interface EmailAuthDAO {

    void insert(EmailAuthVO emailAuth);

    /** 해당 이메일·목적의 가장 최근 인증 건. */
    Optional<EmailAuthVO> selectLatestByEmail(@Param("email") String email, @Param("purpose") String purpose);

    /** 위와 같지만 행을 잠근다. 코드를 확인하고 시도 횟수를 올리는 동안 다른 요청을 기다리게 한다. */
    Optional<EmailAuthVO> selectLatestByEmailForUpdate(@Param("email") String email,
            @Param("purpose") String purpose);

    /** 인증 성공 처리. */
    int updateVerified(@Param("emailAuthId") Long emailAuthId);

    /** 입력 시도 횟수를 하나 올린다. */
    int updateTryCnt(@Param("emailAuthId") Long emailAuthId);

    /** 이 이메일이 해당 목적의 인증을 마친 상태인지 (만료 전 + 인증완료). */
    int countVerified(@Param("email") String email, @Param("purpose") String purpose);

    /** 같은 이메일·목적으로 아직 살아 있는 인증 건을 모두 만료시킨다. */
    int expireByEmail(@Param("email") String email, @Param("purpose") String purpose);

    /** 인증을 마친 건까지 포함해 전부 만료시킨다. 재설정을 끝낸 뒤 코드를 못 쓰게 할 때 쓴다. */
    int expireAllByEmail(@Param("email") String email, @Param("purpose") String purpose);
}
