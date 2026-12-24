package com.ldh.backend.cmn.ntcn.dto;

import java.util.List;

/**
 * 내 최근 알림.
 *
 * @param unreadCnt 읽지 않은 알림 전체 수. items 에 담기지 않은 옛 알림도 센다.
 */
public record NtcnListResponse(int unreadCnt, List<NtcnResponse> items) {
}
