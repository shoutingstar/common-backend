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

    /** 이메일로 사용자를 찾는다. 가입 때 이메일 중복을 막으므로 많아야 한 건이다. */
    Optional<UserVO> selectByEmail(@Param("email") String email);

    void insert(UserVO user);

    /** 비밀번호를 바꾼다. 실패 횟수도 같이 0 으로 돌린다. */
    int updatePassword(@Param("userId") Long userId, @Param("passwordHash") String passwordHash);

    int updateLoginSuccess(@Param("userId") Long userId);

    int updateLoginFail(@Param("userId") Long userId);

    /** 마이페이지에서 고친 내 정보를 저장한다. 아이디·이메일·권한은 건드리지 않는다. */
    int updateProfile(UserVO user);

    /** 프로필 사진 경로를 저장한다. 지울 때는 null 을 넣는다. */
    int updateProfileImage(@Param("userId") Long userId, @Param("proflImgPath") String proflImgPath);

    /** 사용자 목록 (권한 부여 화면용). */
    List<UserVO> selectAll();

    /** 사용자에게 권한을 부여한다. */
/** 관리자가 사용자의 부서를 지정한다. deptId 가 null 이면 부서 미지정으로 되돌린다. */
    int updateDept(@Param("userId") Long userId, @Param("deptId") Long deptId);

        int updateAuthority(@Param("userId") Long userId, @Param("authCd") String authCd);
}
