package com.ldh.backend.cmn.login.dao;

import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.cmn.login.vo.AuthTokenVO;

/** SQL 은 resources/mapper/AuthTokenDAO.xml 에 있다. */
@Mapper
public interface AuthTokenDAO {

    void insert(AuthTokenVO token);

    Optional<AuthTokenVO> selectActiveByValue(@Param("tokenValue") String tokenValue);

    int revokeByValue(@Param("tokenValue") String tokenValue);

    int revokeAllByUserId(@Param("userId") Long userId);
}
