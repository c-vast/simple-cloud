package com.vast.common.web.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 日志脱敏工具：将方法参数/响应序列化为 JSON，并对密码、令牌等敏感字段打码。
 */
public final class SensitiveDataUtils {

    private static final String MASK = "******";
    private static final String[] SENSITIVE_FIELDS = {"password", "pwd", "token", "secret", "credential"};
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private SensitiveDataUtils() {
    }

    /** 将参数数组序列化为脱敏后的 JSON 数组字符串 */
    public static String serializeArgs(Object[] args) {
        if (args == null || args.length == 0) {
            return "[]";
        }
        List<JsonNode> nodes = new ArrayList<>();
        for (Object arg : args) {
            if (arg == null || isSkipType(arg)) {
                continue;
            }
            try {
                nodes.add(maskSensitive(OBJECT_MAPPER.valueToTree(arg)));
            } catch (Exception e) {
                nodes.add(OBJECT_MAPPER.getNodeFactory().textNode(String.valueOf(arg)));
            }
        }
        return writeAsString(nodes);
    }

    /** 对单个返回值序列化并脱敏 */
    public static String serializeResult(Object result) {
        if (result == null || isSkipType(result)) {
            return "null";
        }
        try {
            return writeAsString(maskSensitive(OBJECT_MAPPER.valueToTree(result)));
        } catch (Exception e) {
            return String.valueOf(result);
        }
    }

    private static String writeAsString(List<JsonNode> nodes) {
        try {
            return OBJECT_MAPPER.writeValueAsString(nodes);
        } catch (Exception e) {
            return "[]";
        }
    }

    private static String writeAsString(JsonNode node) {
        try {
            return OBJECT_MAPPER.writeValueAsString(node);
        } catch (Exception e) {
            return "null";
        }
    }

    private static boolean isSkipType(Object arg) {
        return arg instanceof HttpServletRequest
                || arg instanceof HttpServletResponse
                || arg instanceof MultipartFile
                || arg instanceof MultipartFile[];
    }

    private static JsonNode maskSensitive(JsonNode node) {
        if (node == null || node.isNull()) {
            return node;
        }
        if (node.isObject()) {
            ObjectNode obj = (ObjectNode) node;
            Iterator<Map.Entry<String, JsonNode>> fields = obj.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> entry = fields.next();
                if (isSensitive(entry.getKey())) {
                    obj.put(entry.getKey(), MASK);
                } else {
                    obj.set(entry.getKey(), maskSensitive(entry.getValue()));
                }
            }
        } else if (node.isArray()) {
            ArrayNode array = (ArrayNode) node;
            for (int i = 0; i < array.size(); i++) {
                array.set(i, maskSensitive(array.get(i)));
            }
        }
        return node;
    }

    private static boolean isSensitive(String fieldName) {
        String lower = fieldName.toLowerCase(Locale.ROOT);
        for (String keyword : SENSITIVE_FIELDS) {
            if (lower.contains(keyword)) {
                return true;
            }
        }
        return false;
    }
}
