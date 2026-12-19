package com.vast.common.web.result;

import com.vast.common.web.enums.ResultCode;

/**
 * Copyright (C), 2020-2026, c-vast工作室
 *
 * @FileName: ResultWrapper
 * @Author: hechenghao1998@foxmail.com
 * @Date: 2026/2/6 13:26
 * @Description: 统一响应结果封装
 * @since 1.0.0
 */
public class ResultWrapper {
    public static <T> Result<T> success() {
        return new Result<>(ResultCode.SUCCESS);
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(ResultCode.SUCCESS, data);
    }

    public static <T> Result<T> success(String msg) {
        return new Result<>(ResultCode.SUCCESS.getCode(),msg);
    }

    public static <T> Result<T> success(String msg,T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(),msg, data);
    }

    public static <T> Result<T> failure(ResultCode resultCode) {
        return new Result<>(resultCode);
    }

    public static <T> Result<T> failure(Integer code, String message) {
        return new Result<>(code, message);
    }

    public static <T> Result<T> failure(ResultCode resultCode, T data) {
        return new Result<>(resultCode, data);
    }

    public static <T> Result<T> failure(ResultCode resultCode, String message) {
        return new Result<>(resultCode.getCode(),message);
    }
}
