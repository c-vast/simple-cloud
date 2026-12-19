package com.vast.common.web.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.vast.common.web.annotation.Sensitive;
import com.vast.common.web.enums.SensitiveType;

import java.io.IOException;

public class SensitiveSerializer extends JsonSerializer<String> implements ContextualSerializer {
    private SensitiveType sensitiveType;

    // 无参构造，Jackson 初始化时需要
    public SensitiveSerializer() {}

    // 带参构造，用于 createContextual 返回带配置的实例
    public SensitiveSerializer(SensitiveType sensitiveType) {
        this.sensitiveType = sensitiveType;
    }

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (value == null) {
            gen.writeNull();
            return;
        }
        // 执行脱敏
        if (sensitiveType == null) {
            gen.writeString(value);
            return;
        }
        gen.writeString(sensitiveType.mask(value));
    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider prov, BeanProperty property) {
        if (property != null) {
            Sensitive sensitive = property.getAnnotation(Sensitive.class);
            if (sensitive != null) {
                // 返回带有具体脱敏类型的新实例
                return new SensitiveSerializer(sensitive.type());
            }
        }
        return this;
    }
}
