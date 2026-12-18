package com.ldh.backend.cmn.user.dao;

import java.util.List;
import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.cmn.user.vo.UserVO;

/** SQL 은 resources/mapper/UserDAO.xml 에 있다. */
@Mapper
public interface UserDAO {

    Optional<UserVO> selectByLoginId(@Param("loginId") String loginId);

    Optional<UserVO> selectById(@Param("userId") Long userId);

    int countByLoginId(@Param("loginId") String loginId);

    int countByEmail(@Param("email") String email);

    void insert(UserVO user);

    int updateLoginSuccess(@Param("userId") Long userId);

    int updateLoginFail(@Param("userId") Long userId);

    /** 사용자 목록 (권한 부여 화면용). */
    List<UserVO> selectAll();

    /** 사용자에게 권한을 부여한다. */
    int updateAuthority(@Param("userId") Long userId, @Param("authCd") String authCd);
}
