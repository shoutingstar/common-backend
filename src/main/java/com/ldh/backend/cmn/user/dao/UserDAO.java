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

    /** 쓰고 있는 아이디인지. 반려된 신청은 세지 않는다. */
    int countByLoginId(@Param("loginId") String loginId);

    /** 가입에 쓴 이메일인지. 반려된 신청은 세지 않는다. 다시 신청할 수 있어야 하기 때문이다. */
    int countByEmail(@Param("email") String email);

    /** 이메일로 사용자를 찾는다. 가입 때 이메일 중복을 막으므로 많아야 한 건이다. */
    Optional<UserVO> selectByEmail(@Param("email") String email);

    void insert(UserVO user);

    /** 반려된 계정으로 다시 신청한다. 신청 내용을 새로 덮고 승인대기로 돌린다. 반려 상태가 아니면 0. */
    int updateReapply(UserVO user);

    /** 이용 신청 승인. 신청한 권한을 붙이고 정상으로 바꾼다. 승인대기가 아니면 0. */
    int updateApproved(@Param("userId") Long userId, @Param("authCd") String authCd);

    /** 이용 신청 반려. 골랐던 업무권한도 비운다. 승인대기가 아니면 0. */
    int updateRejected(@Param("userId") Long userId);

    /** 비밀번호를 바꾼다. 실패 횟수도 같이 0 으로 돌린다. */
    int updatePassword(@Param("userId") Long userId, @Param("passwordHash") String passwordHash);

    int updateLoginSuccess(@Param("userId") Long userId);

    /** 실패 횟수를 올린다. maxFail 번째면 계정을 잠근다. 정상이 아닌 계정은 건드리지 않는다. */
    int updateLoginFail(@Param("userId") Long userId, @Param("maxFail") int maxFail);

    /** 마이페이지에서 고친 내 정보를 저장한다. 아이디·이메일·권한은 건드리지 않는다. */
    int updateProfile(UserVO user);

    /** 프로필 사진 경로를 저장한다. 지울 때는 null 을 넣는다. */
    int updateProfileImage(@Param("userId") Long userId, @Param("proflImgPath") String proflImgPath);

    /** 사용자 목록 (권한 부여 화면용). 승인대기·반려 계정은 뺀다. */
    List<UserVO> selectAll();

    /** 계정 관리 화면 목록. 조건이 null 이면 가리지 않는다. */
    List<UserVO> selectAccountList(@Param("authCd") String authCd,
            @Param("acntSttsCd") String acntSttsCd,
            @Param("loginIdPattern") String loginIdPattern,
            @Param("offset") int offset, @Param("limit") int limit);

    long countAccountList(@Param("authCd") String authCd,
            @Param("acntSttsCd") String acntSttsCd,
            @Param("loginIdPattern") String loginIdPattern);

    /** 권한·직위·부서·계정상태·업무권한·담당 업무를 한 번에 바꾼다. 상태변경일시는 상태가 실제로 바뀔 때만 찍는다. */
    int updateAccount(@Param("userId") Long userId, @Param("authCd") String authCd,
            @Param("jbpsId") Long jbpsId, @Param("deptId") Long deptId,
            @Param("acntSttsCd") String acntSttsCd, @Param("workAuthId") Long workAuthId,
            @Param("chrgWork") String chrgWork);

    /** 관리자가 사용자의 부서를 지정한다. deptId 가 null 이면 부서 미지정으로 되돌린다. */
    int updateDept(@Param("userId") Long userId, @Param("deptId") Long deptId);

    /** 사용자에게 권한을 부여한다. */
    int updateAuthority(@Param("userId") Long userId, @Param("authCd") String authCd);
}
