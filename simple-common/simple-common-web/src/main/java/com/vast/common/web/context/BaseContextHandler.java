package com.vast.common.web.context;

import java.util.HashMap;
import java.util.Map;

/**
 * Copyright (C), 2020-2021, c-vast
 *
 * @version 1.0.0
 * @className: BaseContextHandler
 * @author: hechenghao1998@foxmail.com
 * @createDate: 2021/7/18 15:50
 * @description: 上下文信息持有者
 */
public final class BaseContextHandler {

    /** 当前登录用户 ID 的上下文 key */
    public static final String KEY_CURRENT_USER_ID = "currentUserId";

    /** 当前登录用户名的上下文 key */
    public static final String KEY_CURRENT_USER = "currentUser";

    private static final int INITIAL_CAPACITY = 16;
    private static final ThreadLocal<Map<String, Object>> THREAD_LOCAL = new ThreadLocal<>();

    private BaseContextHandler() {
    }

    /**
     * 设置当前线程上下文属性。
     *
     * @param key   属性名
     * @param value 属性值
     */
    public static void set(String key, Object value) {
        Map<String, Object> map = THREAD_LOCAL.get();
        if (map == null) {
            map = new HashMap<>(INITIAL_CAPACITY);
            THREAD_LOCAL.set(map);
        }
        map.put(key, value);
    }

    /**
     * 获取当前线程上下文属性。
     *
     * @param key 属性名
     * @return 属性值，不存在时返回 null
     */
    public static Object get(String key) {
        Map<String, Object> map = THREAD_LOCAL.get();
        if (map == null) {
            return null;
        }
        return map.get(key);
    }

    public static void remove() {
        THREAD_LOCAL.remove();
    }
}
