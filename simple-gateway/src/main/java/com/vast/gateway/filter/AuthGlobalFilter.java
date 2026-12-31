package com.vast.gateway.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vast.common.component.JwtComponent;
import com.vast.common.constant.HeaderConstants;
import com.vast.gateway.result.Result;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * 全局鉴权过滤器：校验访问令牌并向网关下游请求透传用户身份头。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Slf4j
@Component
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    private static final String HEADER_AUTHORIZATION = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    private static final String HEADER_USER_ID = HeaderConstants.USER_ID;
    private static final String HEADER_USERNAME = HeaderConstants.USERNAME;
    private static final String CLAIM_USER_ID = "userId";
    private static final int CODE_USER_NOT_LOG_IN = 2001;
    private static final int CODE_USER_TOKEN_EXPIRED = 2003;
    private static final int FILTER_ORDER = 0;
    private static final String EMPTY_JSON_OBJECT = "{}";

    private final JwtComponent jwtComponent;
    private final ObjectMapper objectMapper;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    private static final List<String> WHITE_LIST = Arrays.asList(
            "/api/auths/auth/login",
            "/api/auths/auth/refreshToken",
            "/api/users/user/register",
            "/api/users/v3/api-docs",
            "/api/auths/v3/api-docs",
            "/api/systems/v3/api-docs",
            "/api/notices/v3/api-docs",
            "/api/files/v3/api-docs"
    );

    public AuthGlobalFilter(JwtComponent jwtComponent, ObjectMapper objectMapper) {
        this.jwtComponent = jwtComponent;
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // 白名单放行
        if (WHITE_LIST.stream().anyMatch(p -> pathMatcher.match(p, path))) {
            return chain.filter(exchange);
        }

        // 获取 Token
        String authorization = request.getHeaders().getFirst(HEADER_AUTHORIZATION);
        if (authorization == null || !authorization.startsWith(BEARER_PREFIX)) {
            return unauthorized(exchange, HttpStatus.UNAUTHORIZED, CODE_USER_NOT_LOG_IN, "未登录或 Token 无效");
        }

        String token = authorization.substring(BEARER_PREFIX.length());

        try {
            Claims claims = jwtComponent.parseAccessToken(token);

            Long userId = claims.get(CLAIM_USER_ID, Long.class);
            String username = claims.getSubject();

            ServerHttpRequest mutatedRequest = request.mutate()
                    .header(HEADER_USER_ID, String.valueOf(userId))
                    .header(HEADER_USERNAME, username)
                    .build();

            return chain.filter(exchange.mutate().request(mutatedRequest).build());
        } catch (ExpiredJwtException e) {
            return unauthorized(exchange, HttpStatus.UNAUTHORIZED, CODE_USER_TOKEN_EXPIRED, "Token 已过期");
        } catch (Exception e) {
            log.warn("Token 校验失败, path={}", path, e);
            return unauthorized(exchange, HttpStatus.UNAUTHORIZED, CODE_USER_NOT_LOG_IN, "Token 校验失败");
        }
    }

    @Override
    public int getOrder() {
        return FILTER_ORDER;
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, HttpStatus status, int code, String msg) {
        log.error("鉴权失败, path={}, code={}, msg={}",
                exchange.getRequest().getURI().getPath(), code, msg);
        Result<Void> result = Result.failure(code, msg);
        byte[] body;
        try {
            body = objectMapper.writeValueAsBytes(result);
        } catch (JsonProcessingException e) {
            log.error("序列化鉴权失败响应异常", e);
            body = EMPTY_JSON_OBJECT.getBytes(StandardCharsets.UTF_8);
        }

        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        DataBuffer buffer = response.bufferFactory().wrap(body);
        return response.writeWith(Mono.just(buffer));
    }
}
