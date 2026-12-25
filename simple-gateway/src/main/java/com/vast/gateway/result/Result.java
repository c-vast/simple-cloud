package com.vast.gateway.result;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.IOException;

/**
 * 网关统一响应结构，字段与业务服务的 Result 保持一致。
 *
 * <p>网关基于 WebFlux，不能依赖 spring-boot-starter-web 的 simple-common-web 模块，
 * 因此在网关内定义同构结构以保证前后端 JSON 格式统一。
 *
 * @param <T> 数据类型
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {

    private static final int CODE_SUCCESS = 0;
    private static final String MESSAGE_SUCCESS = "请求成功";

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
     * 构造成功响应。
     *
     * @param data 响应数据
     * @param <T>  响应数据类型
     * @return 成功响应
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(true, CODE_SUCCESS, MESSAGE_SUCCESS, data, System.currentTimeMillis());
    }

    /**
     * 构造失败响应。
     *
     * @param code    状态码
     * @param message 响应消息
     * @param <T>     响应数据类型
     * @return 失败响应
     */
    public static <T> Result<T> failure(int code, String message) {
        return new Result<>(false, code, message, null, System.currentTimeMillis());
    }
}
