package com.vast.common.web.result;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.vast.common.web.enums.ResultCode;
import lombok.AllArgsConstructor;

import java.io.IOException;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Copyright (C), 2020-2026, c-vast工作室
 *
 * @FileName: Result
 * @Author: hechenghao1998@foxmail.com
 * @Date: 2026/2/6 13:19
 * @Description: 响应结果
 * @since 1.0.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Result<T> {

    private static final String SUCCESS_MESSAGE = "success";

    private Boolean success;
    private Integer code;
    private String message;
    private T data;
    @JsonSerialize(using = NumericLongSerializer.class)
    private Long timestamp;

    /** 将 Long 型时间戳序列化为数字的自定义序列化器 */
    public static class NumericLongSerializer extends JsonSerializer<Long> {
        @Override
        public void serialize(Long value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
            gen.writeNumber(value);
        }
    }

    /**
     * 根据结果码构造响应。
     *
     * @param resultCode 结果码
     */
    public Result(ResultCode resultCode) {
        this.code = resultCode.getCode();
        this.message = resultCode.getLocalizedMessage();
        this.success = ResultCode.SUCCESS.getCode().equals(this.code);
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 根据结果码和数据构造响应。
     *
     * @param resultCode 结果码
     * @param data       响应数据
     */
    public Result(ResultCode resultCode, T data) {
        this.code = resultCode.getCode();
        this.message = resultCode.getLocalizedMessage();
        this.success = ResultCode.SUCCESS.getCode().equals(this.code);
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 根据状态码构造响应。
     *
     * @param code 状态码
     */
    public Result(Integer code) {
        this.code = code;
        this.message = SUCCESS_MESSAGE;
        this.success = ResultCode.SUCCESS.getCode().equals(this.code);
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 根据状态码与消息构造响应。
     *
     * @param code    状态码
     * @param message 响应消息
     */
    public Result(Integer code, String message) {
        this.success = ResultCode.SUCCESS.getCode().equals(code);
        this.code = code;
        this.message = message;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 根据状态码、消息与数据构造响应。
     *
     * @param code    状态码
     * @param message 响应消息
     * @param data    响应数据
     */
    public Result(Integer code, String message, T data) {
        this.success = ResultCode.SUCCESS.getCode().equals(code);
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }
}
