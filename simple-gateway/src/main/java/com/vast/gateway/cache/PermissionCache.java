package com.vast.gateway.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vast.common.constant.CacheConstants;
import com.vast.gateway.dto.UserPermissionDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Duration;

/**
 * 网关权限共享缓存（Redis，响应式）。
 *
 * <p>使用 Redis 替代本地缓存，解决多实例网关缓存不一致问题；system 权限变更时
 * 主动删除对应 key，实现缓存即时失效。
 */
@Slf4j
@Component
public class PermissionCache {

    private static final Duration TTL = Duration.ofMinutes(30);

    @Autowired
    private ReactiveStringRedisTemplate redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 读取缓存，未命中或解析失败时返回空 Mono。
     */
    public Mono<UserPermissionDTO> get(Long userId) {
        String key = CacheConstants.PERMISSION_USER_PREFIX + userId;
        return redisTemplate.opsForValue().get(key)
                .flatMap(this::deserialize)
                .doOnNext(permission -> log.info("权限缓存命中, key={}, permissions={}",
                        key, permission.getPermissions() == null ? 0 : permission.getPermissions().size()))
                .onErrorResume(e -> {
                    log.error("读取权限缓存失败, key={}", key, e);
                    return Mono.empty();
                });
    }

    /**
     * 写入缓存，带 TTL 过期。写入失败不影响主流程，但会记录完整异常便于排查。
     */
    public Mono<Void> put(Long userId, UserPermissionDTO permission) {
        String key = CacheConstants.PERMISSION_USER_PREFIX + userId;
        String json;
        try {
            json = objectMapper.writeValueAsString(permission);
        } catch (JsonProcessingException e) {
            log.error("序列化权限缓存失败, key={}", key, e);
            return Mono.empty();
        }
        final String value = json;
        return redisTemplate.opsForValue().set(key, value, TTL)
                .doOnSuccess(success -> log.info("权限缓存写入完成, key={}, success={}, value={}",
                        key, Boolean.TRUE.equals(success), value))
                .onErrorResume(e -> {
                    log.error("写入权限缓存失败, key={}, value={}", key, value, e);
                    return Mono.empty();
                })
                .then();
    }

    private Mono<UserPermissionDTO> deserialize(String json) {
        try {
            return Mono.justOrEmpty(objectMapper.readValue(json, UserPermissionDTO.class));
        } catch (JsonProcessingException e) {
            log.error("反序列化权限缓存失败, json={}", json, e);
            return Mono.empty();
        }
    }
}
