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

    private static final ThreadLocal<Map<String, Object>> THREAD_LOCAL = new ThreadLocal<>();

    private BaseContextHandler() {
    }

    public static void set(String key, Object value) {
        Map<String, Object> map = THREAD_LOCAL.get();
        if (map == null) {
            map = new HashMap<>();
            THREAD_LOCAL.set(map);
        }
        map.put(key, value);
    }

    public static Object get(String key) {
        Map<String, Object> map = THREAD_LOCAL.get();
        if (map == null) {
            map = new HashMap<>();
            THREAD_LOCAL.set(map);
        }
        return map.get(key);
    }

    public static void remove() {
        THREAD_LOCAL.remove();
    }
}
