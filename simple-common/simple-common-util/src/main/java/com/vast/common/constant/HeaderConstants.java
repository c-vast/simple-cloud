package com.vast.common.constant;

/**
 * 跨服务共享的 HTTP 请求头常量。
 */
public final class HeaderConstants {

    /** 内部 Feign 调用标记头：携带此头的请求跳过操作审计 */
    public static final String INTERNAL_CALL = "X-Internal-Call";

    /** 网关透传的登录用户 ID 请求头 */
    public static final String USER_ID = "X-User-Id";

    /** 网关透传的登录用户名请求头 */
    public static final String USERNAME = "X-Username";

    /** 网关透传的语言请求头 */
    public static final String LANG = "X-Lang";

    /** 客户端语言偏好请求头 */
    public static final String ACCEPT_LANGUAGE = "Accept-Language";

    /** 语言参数名 */
    public static final String LANG_PARAM = "lang";

    /** 网关透传的权限标识请求头 */
    public static final String PERMISSIONS = "X-Permissions";

    /** 网关透传的角色编码请求头 */
    public static final String ROLES = "X-Roles";

    private HeaderConstants() {
    }
}
