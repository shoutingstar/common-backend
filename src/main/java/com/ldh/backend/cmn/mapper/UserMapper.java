package com.ldh.backend.cmn.mapper;

import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.cmn.vo.UserVO;

/** SQL 은 resources/mapper/UserMapper.xml 에 있다. */
@Mapper
public interface UserMapper {

    Optional<UserVO> selectByLoginId(@Param("loginId") String loginId);

    Optional<UserVO> selectById(@Param("userId") Long userId);

    int countByLoginId(@Param("loginId") String loginId);

    void insert(UserVO user);

    int updateLoginSuccess(@Param("userId") Long userId);

    int updateLoginFail(@Param("userId") Long userId);
}
