package com.ldh.backend.cmn.administcode.service;

import java.util.List;

import com.ldh.backend.cmn.administcode.dto.LegalDong;

/**
 * 법정동코드를 밖에서 받아 오는 통로.
 *
 * 구현체는 행정안전부 행정표준코드 API 를 쓰는 {@code DataGoKrLegalDongClient} 하나다.
 * 테스트는 이 인터페이스를 대신 끼워 네트워크 없이 돈다.
 */
public interface LegalDongClient {

    /**
     * 지금 쓰이는 법정동 전체. 빠짐없이 받았을 때만 돌려준다.
     * 일부만 받은 채로 돌려주면 받지 못한 코드가 폐지된 것으로 처리되기 때문이다.
     */
    List<LegalDong> fetchAll();

    /** 서비스키가 들어와 있는지. 화면에 동기화 버튼을 열어 줄지 판단하는 데 쓴다. */
    boolean isConfigured();
}
