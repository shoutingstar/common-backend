package com.ldh.backend.cmn.authority.dao;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.cmn.authority.vo.AuthorityVO;

/** SQL 은 resources/mapper/AuthorityDAO.xml 에 있다. */
@Mapper
public interface AuthorityDAO {

    List<AuthorityVO> selectAll();

    int countByCd(@Param("authCd") String authCd);

    /** 권한에 매핑된 메뉴 일련번호 목록. */
    List<Long> selectMenuIds(@Param("authCd") String authCd);

    /** 권한의 메뉴 매핑을 모두 지운다 (교체 저장의 앞 단계). */
    int deleteMenus(@Param("authCd") String authCd);

    /** 메뉴를 지울 때 그 메뉴의 매핑도 함께 지운다. */
    int deleteMenusByMenuId(@Param("menuId") Long menuId);

    /** 권한에 메뉴를 일괄 매핑한다. */
    void insertMenus(@Param("authCd") String authCd, @Param("menuIds") List<Long> menuIds);
}
