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
public final class ResultWrapper {

    private ResultWrapper() {
    }

    /**
     * 构造成功响应。
     *
     * @param <T> 响应数据类型
     * @return 成功响应
     */
    public static <T> Result<T> success() {
        return new Result<>(ResultCode.SUCCESS);
    }

    /**
     * 构造带数据的成功响应。
     *
     * @param data 响应数据
     * @param <T>  响应数据类型
     * @return 成功响应
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(ResultCode.SUCCESS, data);
    }

    /**
     * 构造带消息的成功响应。
     *
     * @param msg 响应消息
     * @param <T> 响应数据类型
     * @return 成功响应
     */
    public static <T> Result<T> success(String msg) {
        return new Result<>(ResultCode.SUCCESS.getCode(), msg);
    }

    /**
     * 构造带消息和数据的成功响应。
     *
     * @param msg  响应消息
     * @param data 响应数据
     * @param <T>  响应数据类型
     * @return 成功响应
     */
    public static <T> Result<T> success(String msg, T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), msg, data);
    }

    /**
     * 根据结果码构造失败响应。
     *
     * @param resultCode 结果码
     * @param <T>        响应数据类型
     * @return 失败响应
     */
    public static <T> Result<T> failure(ResultCode resultCode) {
        return new Result<>(resultCode);
    }

    /**
     * 根据状态码与消息构造失败响应。
     *
     * @param code    状态码
     * @param message 响应消息
     * @param <T>     响应数据类型
     * @return 失败响应
     */
    public static <T> Result<T> failure(Integer code, String message) {
        return new Result<>(code, message);
    }

    /**
     * 根据结果码与数据构造失败响应。
     *
     * @param resultCode 结果码
     * @param data       响应数据
     * @param <T>        响应数据类型
     * @return 失败响应
     */
    public static <T> Result<T> failure(ResultCode resultCode, T data) {
        return new Result<>(resultCode, data);
    }

    /**
     * 根据结果码与自定义消息构造失败响应。
     *
     * @param resultCode 结果码
     * @param message    响应消息
     * @param <T>        响应数据类型
     * @return 失败响应
     */
    public static <T> Result<T> failure(ResultCode resultCode, String message) {
        return new Result<>(resultCode.getCode(), message);
    }
}
