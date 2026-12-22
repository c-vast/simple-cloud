package com.vast.common.web.enums;

import lombok.Getter;

/**
 * Copyright (C), 2020-2026, c-vast工作室
 *
 * @FileName: ResultCode
 * @Author: hechenghao1998@foxmail.com
 * @Date: 2026/2/6 13:27
 * @Description:
 * @since 1.0.0
 */
@Getter
public enum ResultCode {
    SUCCESS(0, "请求成功"),
    FAILURE(1, "请求失败"),
    PARAM_IS_INVALID(1001, "参数无效"),
    PARAM_IS_BLANK(1002, "参数为空"),
    PARAM_TYPE_BIND_ERROR(1003, "参数类型错误"),
    PARAM_NOT_COMPLETE(1004, "参数缺失"),
    PARAM_VALIDATION_ERROR(1005,"参数未通过校验"),
    PARAM_ERROR(1006,"参数不正确"),
    DUPLICATE_KEY_ERROR(1007,"参数重复"),
    RESOURCE_NOT_FOUND(1008, "请求的资源不存在"),
    METHOD_NOT_ALLOWED(1009, "请求方法不支持"),
    USER_NOT_LOG_IN(2001, "用户未登录"),
    USER_LOGIN_ERROR(2002, "账号不存在或密码错误"),
    USER_TOKEN_EXPIRED(2003,"用户令牌不存在或令牌过期"),
    NO_PERMISSION(2004, "无权限访问"),
    REMOTE_CALL_FAILED(3001, "远程调用失败"),
    SYSTEM_ERROR(10000, "系统异常，请稍后重试");

    private final Integer code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
