package com.ldh.backend.cmn.map.dto;

/**
 * 화면이 지도를 띄울 때 쓰는 값.
 *
 * 브이월드 배경지도와 3D 지도는 브라우저가 직접 부르므로 인증키가 화면까지 간다.
 * 그래서 인증키는 브이월드에 등록한 도메인에서만 쓰이게 발급받는다.
 *
 * @param configured 인증키가 들어와 있는지. false 면 나머지 값도 비어 있다
 * @param domain     인증키를 발급받을 때 적은 서비스 URL
 */
public record MapConfigResponse(boolean configured, String apiKey, String domain, String baseUrl) {
}
