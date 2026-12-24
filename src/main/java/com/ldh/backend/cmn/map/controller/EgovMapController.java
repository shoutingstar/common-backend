package com.ldh.backend.cmn.map.controller;

import java.time.Duration;
import java.util.List;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ldh.backend.cmn.map.dto.AddressResponse;
import com.ldh.backend.cmn.map.dto.MapConfigResponse;
import com.ldh.backend.cmn.map.dto.ParcelResponse;
import com.ldh.backend.cmn.map.service.EgovMapService;

/** 지도 API. 로그인한 사용자면 누구나 쓴다. */
@RestController
@RequestMapping("/api/map")
public class EgovMapController {

    private final EgovMapService mapService;

    public EgovMapController(EgovMapService mapService) {
        this.mapService = mapService;
    }

    @GetMapping("/config")
    public MapConfigResponse config() {
        return mapService.selectConfig();
    }

    /**
     * 연속지적도 그림 한 칸.
     * 브이월드 WMS 는 다른 출처에서 읽는 것을 허락하지 않아 3D 지도가 쓰지 못한다. 그래서 서버를 거친다.
     * 하루 호출 한도를 아끼려고 본 칸은 브라우저가 하루 동안 다시 쓴다.
     */
    @GetMapping("/cadastral/{z}/{x}/{y}")
    public ResponseEntity<byte[]> cadastralTile(@PathVariable int z, @PathVariable int x,
            @PathVariable int y, @RequestParam(defaultValue = "false") boolean line) {
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .cacheControl(CacheControl.maxAge(Duration.ofDays(1)).cachePrivate())
                .body(mapService.selectCadastralTile(z, x, y, line));
    }

    @GetMapping("/parcel")
    public ParcelResponse parcel(@RequestParam double lon, @RequestParam double lat) {
        return mapService.selectParcel(lon, lat);
    }

    @GetMapping("/addresses")
    public List<AddressResponse> addresses(@RequestParam String keyword) {
        return mapService.selectAddressList(keyword);
    }
}
