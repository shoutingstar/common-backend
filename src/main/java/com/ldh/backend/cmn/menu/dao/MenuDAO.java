package com.ldh.backend.cmn.menu.dao;

import java.util.List;
import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.cmn.menu.vo.MenuVO;

/** SQL 은 resources/mapper/MenuDAO.xml 에 있다. */
@Mapper
public interface MenuDAO {

    /** 전체 메뉴를 정렬순서대로 조회한다 (관리 화면용. 미사용 메뉴도 포함). */
    List<MenuVO> selectAll();

    /** 지정한 권한에 매핑된 사용 중인 메뉴만 조회한다 (사이드바용). */
    List<MenuVO> selectByAuthCd(@Param("authCd") String authCd);

    Optional<MenuVO> selectById(@Param("menuId") Long menuId);

    /** 하위 메뉴 개수. 삭제 전에 확인한다. */
    int countChildren(@Param("menuId") Long menuId);

    void insert(MenuVO menu);

    int update(MenuVO menu);

    int delete(@Param("menuId") Long menuId);
}
