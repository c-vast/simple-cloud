package com.vast.common.constant;

/**
 * 跨服务共享的缓存常量。
 */
public final class CacheConstants {

    /** 网关用户权限缓存 key 前缀（网关写入、system 失效，必须一致） */
    public static final String PERMISSION_USER_PREFIX = "gateway:permission:user:";

    private CacheConstants() {
    }
}
