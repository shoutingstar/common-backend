package com.ldh.backend.cmn.map.service;

import java.util.List;

import com.ldh.backend.cmn.map.dto.AddressResponse;
import com.ldh.backend.cmn.map.dto.MapConfigResponse;
import com.ldh.backend.cmn.map.dto.ParcelResponse;

/** 지도. 데이터는 모두 브이월드(국토교통부)에서 받고 우리 DB 에는 두지 않는다. */
public interface EgovMapService {

    MapConfigResponse selectConfig();

    /**
     * 연속지적도 그림 한 칸 (PNG). 칸 번호는 배경지도와 같은 구글 방식이다.
     *
     * @param lineOnly 경계선만 그린 그림. 3D 지도가 쓴다
     */
    byte[] selectCadastralTile(int z, int x, int y, boolean lineOnly);

    /** 그 위치의 필지. 없으면 NotFoundException 을 던진다. */
    ParcelResponse selectParcel(double lon, double lat);

    /** 지번주소와 도로명주소에서 함께 찾는다. */
    List<AddressResponse> selectAddressList(String keyword);
}
