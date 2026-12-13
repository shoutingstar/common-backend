package com.ldh.backend.cmn.util;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.ldh.backend.cmn.exception.UnauthorizedException;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/**
 * JWT 발급·검증 유틸.
 *
 * 서명 키는 환경변수 JWT_SECRET 으로 주입한다. 비어 있으면 기동 시 임의 키를 만들어 쓰는데,
 * 이 경우 재기동하면 기존 토큰이 전부 무효가 되므로 운영에서는 반드시 값을 지정해야 한다.
 * 비밀 값을 저장소에 넣지 않기 위한 처리다.
 */
@Component
public class JwtProvider {

    private static final Logger log = LoggerFactory.getLogger(JwtProvider.class);

    private final SecretKey key;
    private final Duration accessTokenValidity;
    private final Duration refreshTokenValidity;

    public JwtProvider(
            @Value("${app.jwt.secret:}") String secret,
            @Value("${app.jwt.access-token-validity:PT30M}") Duration accessTokenValidity,
            @Value("${app.jwt.refresh-token-validity:P14D}") Duration refreshTokenValidity) {
        if (secret == null || secret.isBlank()) {
            log.warn("app.jwt.secret 이 비어 있어 임의 키로 기동한다. 재기동 시 기존 토큰은 모두 무효가 된다. "
                    + "운영 환경에서는 JWT_SECRET 환경변수를 반드시 지정할 것.");
            this.key = Jwts.SIG.HS256.key().build();
        } else if (secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("app.jwt.secret 은 32바이트(UTF-8) 이상이어야 한다.");
        } else {
            this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        }
        this.accessTokenValidity = accessTokenValidity;
        this.refreshTokenValidity = refreshTokenValidity;
    }

    /** Access 토큰 발급. subject 는 사용자 일련번호. */
    public String createAccessToken(Long userId, String loginId) {
        return create(userId, loginId, "ACCESS", accessTokenValidity);
    }

    /** Refresh 토큰 발급. */
    public String createRefreshToken(Long userId, String loginId) {
        return create(userId, loginId, "REFRESH", refreshTokenValidity);
    }

    private String create(Long userId, String loginId, String type, Duration validity) {
        Instant now = Instant.now();
        return Jwts.builder()
                // jti: 같은 초에 발급해도 토큰 값이 겹치지 않도록 고유 ID 를 넣는다.
                .id(UUID.randomUUID().toString())
                .subject(String.valueOf(userId))
                .claim("loginId", loginId)
                .claim("type", type)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(validity)))
                .signWith(key)
                .compact();
    }

    /**
     * 토큰을 검증하고 claims 를 돌려준다.
     *
     * @throws UnauthorizedException 서명이 틀리거나 만료되었을 때
     */
    public Claims parse(String token, String expectedType) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            if (!expectedType.equals(claims.get("type", String.class))) {
                throw new UnauthorizedException("토큰 유형이 올바르지 않습니다.");
            }
            return claims;
        } catch (JwtException | IllegalArgumentException e) {
            throw new UnauthorizedException("유효하지 않은 토큰입니다.");
        }
    }

    public Long getUserId(Claims claims) {
        return Long.valueOf(claims.getSubject());
    }

    public Duration getAccessTokenValidity() {
        return accessTokenValidity;
    }

    public Duration getRefreshTokenValidity() {
        return refreshTokenValidity;
    }
}
