package com.ldh.backend.cmn.ntcn.dao;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.cmn.ntcn.vo.NtcnVO;

/** 알림 DAO. SQL 은 mapper/NtcnDAO.xml */
@Mapper
public interface NtcnDAO {

    void insert(NtcnVO ntcn);

    /** 정상 계정인 관리자마다 한 줄씩 넣는다. exceptUserId 는 뺀다. */
    int insertForAdmins(@Param("ntcn") NtcnVO ntcn, @Param("exceptUserId") Long exceptUserId);

    /** 최근 알림부터 limit 건. */
    List<NtcnVO> selectMyList(@Param("userId") Long userId, @Param("limit") int limit);

    int countMyUnread(Long userId);

    /** 이미 읽었으면 처음 읽은 때를 그대로 둔다. 내 알림이 아니면 0. */
    int updateRead(@Param("userId") Long userId, @Param("ntcnId") Long ntcnId);

    /** lastNtcnId 까지의 읽지 않은 알림을 모두 읽음으로 바꾼다. */
    int updateReadUpTo(@Param("userId") Long userId, @Param("lastNtcnId") Long lastNtcnId);
}
