package com.vast.gateway.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vast.common.constant.HeaderConstants;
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
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 权限透传过滤器：在鉴权过滤器之后执行，查询用户权限并写入请求头透传下游服务。
 *
 * <p>网关侧仅做权限缓存与透传，接口级鉴权由业务服务的 @RequirePermission 注解完成。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Slf4j
@Component
public class PermissionGlobalFilter implements GlobalFilter, Ordered {

    private static final String HEADER_USER_ID = HeaderConstants.USER_ID;
    private static final String HEADER_PERMISSIONS = HeaderConstants.PERMISSIONS;
    private static final String HEADER_ROLES = HeaderConstants.ROLES;
    private static final String FIELD_PERMISSIONS = "permissions";
    private static final String FIELD_ROLE_CODES = "roleCodes";
    private static final String EMPTY_JSON_ARRAY = "[]";
    private static final int FILTER_ORDER = 1;
    private static final Pattern DIGITS_PATTERN = Pattern.compile("^\\d+$");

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

        if (!DIGITS_PATTERN.matcher(userIdHeader).matches()) {
            log.warn("非法用户ID, userId={}, path={}", userIdHeader, path);
            return chain.filter(exchange);
        }
        Long userId = Long.valueOf(userIdHeader);

        // 先读缓存，未命中则查远程并回填缓存
        Mono<UserPermissionDTO> cached = permissionCache.get(userId);
        return cached.switchIfEmpty(
                        permissionClient.getUserPermissions(userId)
                                .defaultIfEmpty(new Result<UserPermissionDTO>())
                                .flatMap(result -> {
                                    if (!Boolean.TRUE.equals(result.getSuccess())) {
                                        log.error("查询用户权限失败, userId={}", userId);
                                        return Mono.empty();
                                    }
                                    Object data = result.getData();
                                    if (!(data instanceof Map)) {
                                        log.error("查询用户权限响应数据格式非法, userId={}", userId);
                                        return Mono.empty();
                                    }
                                    Map<?, ?> resultData = (Map<?, ?>) data;
                                    UserPermissionDTO permission = new UserPermissionDTO();
                                    permission.setPermissions(toStringList(resultData.get(FIELD_PERMISSIONS)));
                                    permission.setRoleCodes(toStringList(resultData.get(FIELD_ROLE_CODES)));
                                    permission.setUserId(userId);
                                    return permissionCache.put(userId, permission).thenReturn(permission);
                                }))
                .flatMap(permission -> chain.filter(withPermissionHeaders(exchange, permission)));
    }

    private List<String> toStringList(Object value) {
        if (!(value instanceof List)) {
            return Collections.emptyList();
        }
        List<?> list = (List<?>) value;
        for (Object item : list) {
            if (!(item instanceof String)) {
                return Collections.emptyList();
            }
        }
        @SuppressWarnings("unchecked")
        List<String> stringList = (List<String>) list;
        return stringList;
    }

    private ServerWebExchange withPermissionHeaders(ServerWebExchange exchange, UserPermissionDTO permission) {
        List<String> permissions = permission.getPermissions() == null
                ? Collections.emptyList() : permission.getPermissions();
        List<String> roleCodes = permission.getRoleCodes() == null
                ? Collections.emptyList() : permission.getRoleCodes();
        ServerHttpRequest request = exchange.getRequest().mutate()
                .header(HEADER_PERMISSIONS, toJson(permissions))
                .header(HEADER_ROLES, toJson(roleCodes))
                .build();
        return exchange.mutate().request(request).build();
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            log.error("序列化权限信息失败", e);
            return EMPTY_JSON_ARRAY;
        }
    }

    @Override
    public int getOrder() {
        return FILTER_ORDER;
    }
}
