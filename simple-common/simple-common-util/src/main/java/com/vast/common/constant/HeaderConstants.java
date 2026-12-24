package com.vast.common.constant;

/**
 * 跨服务共享的 HTTP 请求头常量。
 */
public final class HeaderConstants {

    /** 内部 Feign 调用标记头：携带此头的请求跳过操作审计 */
    public static final String INTERNAL_CALL = "X-Internal-Call";

    private HeaderConstants() {
    }
}
