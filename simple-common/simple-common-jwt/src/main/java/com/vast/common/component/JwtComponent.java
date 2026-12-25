package com.vast.common.component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 令牌生成与解析组件。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Component
public class JwtComponent {

    private static final String CLAIM_USER_ID = "userId";
    private static final String CLAIM_TYPE = "type";
    private static final String TYPE_ACCESS = "access";
    private static final String TYPE_REFRESH = "refresh";

    private final SecretKey secretKey;
    private final long accessTokenExpirationMs;
    private final long refreshTokenExpirationMs;

    /**
     * 构造 JWT 组件。
     *
     * @param secret                    签名密钥
     * @param accessTokenExpirationMs   访问令牌有效期，单位毫秒
     * @param refreshTokenExpirationMs  刷新令牌有效期，单位毫秒
     */
    public JwtComponent(@Value("${jwt.secret}") String secret,
                        @Value("${jwt.access-token-expiration}") long accessTokenExpirationMs,
                        @Value("${jwt.refresh-token-expiration}") long refreshTokenExpirationMs) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenExpirationMs = accessTokenExpirationMs;
        this.refreshTokenExpirationMs = refreshTokenExpirationMs;
    }

    /**
     * 生成访问令牌。
     *
     * @param userId   用户 ID
     * @param username 用户名
     * @return 访问令牌
     */
    public String createAccessToken(Long userId, String username) {
        return Jwts.builder()
                .setSubject(username)
                .claim(CLAIM_USER_ID, userId)
                .claim(CLAIM_TYPE, TYPE_ACCESS)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + accessTokenExpirationMs))
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 生成刷新令牌。
     *
     * @param userId   用户 ID
     * @param username 用户名
     * @return 刷新令牌
     */
    public String createRefreshToken(Long userId, String username) {
        return Jwts.builder()
                .setSubject(username)
                .claim(CLAIM_USER_ID, userId)
                .claim(CLAIM_TYPE, TYPE_REFRESH)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + refreshTokenExpirationMs))
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 解析并校验访问令牌。
     *
     * @param token 访问令牌
     * @return 令牌声明
     * @throws IllegalArgumentException 令牌类型不是访问令牌时抛出
     */
    public Claims parseAccessToken(String token) {
        Claims claims = parseToken(token);
        if (!TYPE_ACCESS.equals(claims.get(CLAIM_TYPE))) {
            throw new IllegalArgumentException("不是有效的 Access Token");
        }
        return claims;
    }

    /**
     * 解析并校验刷新令牌。
     *
     * @param token 刷新令牌
     * @return 令牌声明
     * @throws IllegalArgumentException 令牌类型不是刷新令牌时抛出
     */
    public Claims parseRefreshToken(String token) {
        Claims claims = parseToken(token);
        if (!TYPE_REFRESH.equals(claims.get(CLAIM_TYPE))) {
            throw new IllegalArgumentException("不是有效的 Refresh Token");
        }
        return claims;
    }

    private Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
