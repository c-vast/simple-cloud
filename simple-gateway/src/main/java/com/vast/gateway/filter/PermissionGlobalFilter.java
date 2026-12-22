package com.vast.gateway.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vast.gateway.cache.PermissionCache;
import com.vast.gateway.client.PermissionClient;
import com.vast.gateway.dto.UserPermissionDTO;
import com.vast.gateway.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 权限透传过滤器：在鉴权过滤器之后执行，查询用户权限并写入请求头透传下游服务。
 *
 * <p>网关侧仅做权限缓存与透传，接口级鉴权由业务服务的 @RequirePermission 注解完成。
 */
@Slf4j
@Component
public class PermissionGlobalFilter implements GlobalFilter, Ordered {

    private static final String HEADER_USER_ID = "X-User-Id";
    private static final String HEADER_PERMISSIONS = "X-Permissions";
    private static final String HEADER_ROLES = "X-Roles";

    private static final List<String> SKIP_PATHS = Arrays.asList(
            "/api/auths/auth/login",
            "/api/auths/auth/refreshToken",
            "/api/users/user/register"
    );

    @Autowired
    private PermissionClient permissionClient;
    @Autowired
    private PermissionCache permissionCache;
    @Autowired
    private ObjectMapper objectMapper;

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        if (SKIP_PATHS.stream().anyMatch(p -> pathMatcher.match(p, path))) {
            return chain.filter(exchange);
        }

        String userIdHeader = exchange.getRequest().getHeaders().getFirst(HEADER_USER_ID);
        if (!StringUtils.hasText(userIdHeader)) {
            // 未登录请求由 AuthGlobalFilter 拦截，此处直接放行
            return chain.filter(exchange);
        }

        Long userId;
        try {
            userId = Long.valueOf(userIdHeader);
        } catch (NumberFormatException e) {
            log.warn("非法用户ID: {}", userIdHeader);
            return chain.filter(exchange);
        }

        // 先读缓存，未命中则查远程并回填缓存
        Mono<UserPermissionDTO> cached = permissionCache.get(userId);
        return cached.switchIfEmpty(
                        permissionClient.getUserPermissions(userId)
                                .defaultIfEmpty(new Result<UserPermissionDTO>())
                                .flatMap(result -> {
                                    if (!result.getSuccess()) {
                                        log.error("查询用户权限失败, userId={}", userId);
                                        return Mono.empty();
                                    }
                                    UserPermissionDTO permission = new UserPermissionDTO();
                                    Map<String, Object> resultData = (Map<String, Object>) result.getData();
                                    permission.setPermissions((List<String>) resultData.get("permissions"));
                                    permission.setRoleCodes((List<String>) resultData.get("roleCodes"));
                                    permission.setUserId(userId);
                                    return permissionCache.put(userId, permission).thenReturn(permission);
                                }))
                .flatMap(permission -> chain.filter(withPermissionHeaders(exchange, permission)));
    }

    private ServerWebExchange withPermissionHeaders(ServerWebExchange exchange, UserPermissionDTO permission) {
        ServerHttpRequest request = exchange.getRequest().mutate()
                .header(HEADER_PERMISSIONS, toJson(permission.getPermissions()))
                .header(HEADER_ROLES, toJson(permission.getRoleCodes()))
                .build();
        return exchange.mutate().request(request).build();
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            log.error("序列化权限信息失败", e);
            return "[]";
        }
    }

    @Override
    public int getOrder() {
        return 1;
    }
}
