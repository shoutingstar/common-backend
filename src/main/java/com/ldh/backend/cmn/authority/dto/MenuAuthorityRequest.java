package com.ldh.backend.cmn.authority.dto;

import java.util.List;

/**
 * 권한에 매핑할 메뉴 목록. 전달된 목록으로 통째로 교체한다.
 * 빈 목록을 보내면 해당 권한의 메뉴 매핑이 모두 해제된다.
 */
public record MenuAuthorityRequest(List<Long> menuIds) {

    public List<Long> menuIdsOrEmpty() {
        return menuIds == null ? List.of() : menuIds;
    }
}
