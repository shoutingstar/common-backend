package com.ldh.backend.cmn.map.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.databind.JsonNode;
import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.map.dto.AddressResponse;
import com.ldh.backend.cmn.map.dto.MapConfigResponse;
import com.ldh.backend.cmn.map.dto.ParcelResponse;
import com.ldh.backend.cmn.map.service.EgovMapService;

@Service("mapService")
public class EgovMapServiceImpl extends EgovAbstractServiceImpl implements EgovMapService {

    /** 웹 메르카토르(EPSG:3857) 지도의 한쪽 끝 좌표 (m). */
    private static final double MERCATOR_EDGE = 20037508.342789244;

    /** 브이월드 배경지도가 있는 확대 단계. */
    private static final int MIN_ZOOM = 6;
    private static final int MAX_ZOOM = 19;

    /** 지적도 그림 한 칸의 픽셀 수. 3D 는 한 칸이 화면에서 더 크게 보여 두 배로 받는다. */
    private static final int TILE_SIZE = 256;
    private static final int TILE_SIZE_3D = 512;

    /** 주소 종류마다 보여 줄 건수. */
    private static final int ADDRESS_SIZE = 10;

    private final VworldClient vworldClient;

    public EgovMapServiceImpl(VworldClient vworldClient) {
        this.vworldClient = vworldClient;
    }

    @Override
    public MapConfigResponse selectConfig() {
        return vworldClient.isConfigured()
                ? new MapConfigResponse(true, vworldClient.getApiKey(), vworldClient.getDomain(),
                        vworldClient.getBaseUrl())
                : new MapConfigResponse(false, null, null, null);
    }

    @Override
    public byte[] selectCadastralTile(int z, int x, int y, boolean lineOnly) {
        if (z < MIN_ZOOM || z > MAX_ZOOM || x < 0 || y < 0 || x >= 1 << z || y >= 1 << z) {
            throw new BadRequestException("지도 범위를 벗어났습니다.");
        }
        double size = 2 * MERCATOR_EDGE / (1 << z);
        double minX = -MERCATOR_EDGE + x * size;
        double maxY = MERCATOR_EDGE - y * size;
        String pixels = String.valueOf(lineOnly ? TILE_SIZE_3D : TILE_SIZE);

        return vworldClient.getImage("/req/wms", Map.ofEntries(
                Map.entry("service", "WMS"),
                Map.entry("request", "GetMap"),
                Map.entry("version", "1.3.0"),
                Map.entry("layers", "lp_pa_cbnd_bonbun,lp_pa_cbnd_bubun"),
                // 브이월드가 2D 용과 3D 용으로 정해 둔 스타일
                Map.entry("styles", lineOnly ? "lp_pa_cbnd_bonbun_line,lp_pa_cbnd_bubun_line"
                        : "lp_pa_cbnd_bonbun,lp_pa_cbnd_bubun"),
                Map.entry("crs", "EPSG:3857"),
                Map.entry("bbox", minX + "," + (maxY - size) + "," + (minX + size) + "," + maxY),
                Map.entry("width", pixels),
                Map.entry("height", pixels),
                Map.entry("format", "image/png"),
                Map.entry("transparent", "true")));
    }

    @Override
    public ParcelResponse selectParcel(double lon, double lat) {
        if (!(lon >= -180 && lon <= 180 && lat >= -90 && lat <= 90)) {
            throw new BadRequestException("좌표가 올바르지 않습니다.");
        }
        JsonNode feature = vworldClient.getJson("/req/data", Map.of(
                "service", "data",
                "version", "2.0",
                "request", "GetFeature",
                "data", "LP_PA_CBND_BUBUN",
                "geomFilter", "POINT(" + lon + " " + lat + ")",
                "crs", "EPSG:4326",
                "format", "json",
                "size", "1"))
                .path("result").path("featureCollection").path("features").path(0);
        if (feature.isMissingNode()) {
            throw new NotFoundException("이 위치에는 필지 정보가 없습니다.");
        }

        JsonNode properties = feature.path("properties");
        return new ParcelResponse(
                text(properties, "pnu"),
                text(properties, "jibun"),
                text(properties, "addr"),
                toLong(text(properties, "jiga")),
                text(properties, "gosi_year"),
                text(properties, "gosi_month"),
                feature.path("geometry"));
    }

    @Override
    public List<AddressResponse> selectAddressList(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            throw new BadRequestException("검색할 주소를 입력해 주세요.");
        }
        List<AddressResponse> addresses = new ArrayList<>();
        // 브이월드는 지번주소와 도로명주소를 한 번에 찾아 주지 않는다.
        for (String category : List.of("PARCEL", "ROAD")) {
            JsonNode items = vworldClient.getJson("/req/search", Map.of(
                    "service", "search",
                    "version", "2.0",
                    "request", "search",
                    "type", "ADDRESS",
                    "category", category,
                    "query", keyword.strip(),
                    "crs", "EPSG:4326",
                    "format", "json",
                    "size", String.valueOf(ADDRESS_SIZE)))
                    .path("result").path("items");
            for (JsonNode item : items) {
                JsonNode address = item.path("address");
                JsonNode point = item.path("point");
                addresses.add(new AddressResponse(
                        text(address, "road"),
                        text(address, "parcel"),
                        text(address, "bldnm"),
                        point.path("x").asDouble(),
                        point.path("y").asDouble()));
            }
        }
        return addresses;
    }

    /** 빈 값은 null 로 맞춘다. */
    private static String text(JsonNode node, String name) {
        String value = node.path(name).asText("").strip();
        return value.isEmpty() || "null".equals(value) ? null : value;
    }

    private static Long toLong(String value) {
        try {
            return value == null ? null : Long.valueOf(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
