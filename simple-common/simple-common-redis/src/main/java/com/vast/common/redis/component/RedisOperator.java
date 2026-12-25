package com.vast.common.redis.component;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Redis 缓存操作工具类，基于 RedisTemplate 封装。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Component
public class RedisOperator {

    private static final long SCAN_COUNT = 100L;
    private static final int SCAN_INITIAL_CAPACITY = 64;

    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 获取底层 RedisTemplate。
     *
     * @return RedisTemplate 实例
     */
    public RedisTemplate getRedisTemplate() {
        return redisTemplate;
    }

    /**
     * 按模式查询匹配的 key。
     *
     * @param pattern 匹配模式
     * @return 匹配的 key 集合
     */
    public Set<String> keys(String pattern) {
        return redisTemplate.keys(pattern);
    }

    /**
     * 使用 SCAN 游标迭代匹配模式的 key，避免 KEYS 命令阻塞 Redis。
     *
     * @param pattern 匹配模式，如 cache:prefix:*
     * @return 匹配的 key 集合
     */
    public Set<String> scan(String pattern) {
        Set<String> keys = new HashSet<>(SCAN_INITIAL_CAPACITY);
        ScanOptions options = ScanOptions.scanOptions().match(pattern).count(SCAN_COUNT).build();
        try (Cursor<String> cursor = redisTemplate.scan(options)) {
            while (cursor.hasNext()) {
                keys.add(cursor.next());
            }
        }
        return keys;
    }

    /**
     * 删除指定 key。
     *
     * @param key 缓存键
     */
    public void del(String key) {
        redisTemplate.delete(key);
    }

    /**
     * 设置字符串缓存。
     *
     * @param key   缓存键
     * @param value 缓存值
     */
    public void set(String key, String value) {
        redisTemplate.opsForValue().set(key, value);
    }

    /**
     * 设置带过期时间的字符串缓存。
     *
     * @param key     缓存键
     * @param value   缓存值
     * @param timeout 过期时间，单位秒
     */
    public void set(String key, String value, long timeout) {
        redisTemplate.opsForValue().set(key, value, timeout, TimeUnit.SECONDS);
    }

    /**
     * 获取字符串缓存。
     *
     * @param key 缓存键
     * @return 缓存值，不存在时返回 null
     */
    public String get(String key) {
        return (String) redisTemplate.opsForValue().get(key);
    }

    /**
     * 判断 key 是否存在。
     *
     * @param key 缓存键
     * @return 存在返回 true
     */
    public boolean exists(String key) {
        return redisTemplate.hasKey(key);
    }

    /**
     * 设置 Hash 字段值。
     *
     * @param key   缓存键
     * @param field 字段名
     * @param value 字段值
     */
    public void hashSet(String key, String field, Object value) {
        redisTemplate.opsForHash().put(key, field, value);
    }

    /**
     * 批量设置 Hash 字段。
     *
     * @param key   缓存键
     * @param value 字段映射
     */
    public void hashSetAll(String key, Map<Object, Object> value) {
        redisTemplate.opsForHash().putAll(key, value);
    }

    /**
     * 设置 key 的过期时间（秒）。
     *
     * @param key     缓存键
     * @param timeout 过期时间，单位秒
     */
    public void expire(String key, long timeout) {
        redisTemplate.expire(key, timeout, TimeUnit.SECONDS);
    }

    /**
     * 判断 Hash 字段是否存在。
     *
     * @param key   缓存键
     * @param field 字段名
     * @return 存在返回 true
     */
    public boolean hashExists(String key, String field) {
        return redisTemplate.opsForHash().hasKey(key, field);
    }

    /**
     * 获取 Hash 字段值。
     *
     * @param key   缓存键
     * @param field 字段名
     * @return 字段值
     */
    public Object hashGet(String key, String field) {
        return redisTemplate.opsForHash().get(key, field);
    }

    /**
     * 删除 Hash 中的指定字段。
     *
     * @param key    缓存键
     * @param fields 字段名列表
     */
    public void hashDel(String key, Object... fields) {
        redisTemplate.opsForHash().delete(key, fields);
    }

    /**
     * 获取 Hash 全部字段。
     *
     * @param key 缓存键
     * @return 字段映射
     */
    public Map<Object, Object> hashGetAll(String key) {
        return redisTemplate.opsForHash().entries(key);
    }

    /**
     * 批量获取字符串缓存值。
     *
     * @param keys 缓存键集合
     * @return 缓存值列表
     */
    public List<String> getValues(Collection<String> keys) {
        return redisTemplate.opsForValue().multiGet(keys);
    }
}
