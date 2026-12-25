package com.vast.gateway.result;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.IOException;
import lombok.NoArgsConstructor;

/**
 * 网关统一响应结构，字段与业务服务的 Result 保持一致。
 *
 * <p>网关基于 WebFlux，不能依赖 spring-boot-starter-web 的 simple-common-web 模块，
 * 因此在网关内定义同构结构以保证前后端 JSON 格式统一。
 *
 * @param <T> 数据类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {

    private Boolean success;
    private Integer code;
    private String message;
    private T data;
    @JsonSerialize(using = NumericLongSerializer.class)
    private Long timestamp;

    public static class NumericLongSerializer extends JsonSerializer<Long> {
        @Override
        public void serialize(Long value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
            gen.writeNumber(value);
        }
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(true, 0, "请求成功", data, System.currentTimeMillis());
    }

    public static <T> Result<T> failure(int code, String message) {
        return new Result<>(false, code, message, null, System.currentTimeMillis());
    }
}
