package com.ldh.backend.cmn.mapper;

import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.cmn.vo.AuthTokenVO;

/** SQL 은 resources/mapper/AuthTokenMapper.xml 에 있다. */
@Mapper
public interface AuthTokenMapper {

    void insert(AuthTokenVO token);

    Optional<AuthTokenVO> selectActiveByValue(@Param("tokenValue") String tokenValue);

    int revokeByValue(@Param("tokenValue") String tokenValue);

    int revokeAllByUserId(@Param("userId") Long userId);
}
