package com.vast.common.web.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 日志脱敏工具：将方法参数/响应序列化为 JSON，并对密码、令牌等敏感字段打码。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Slf4j
public final class SensitiveDataUtils {

    private static final String MASK = "******";
    private static final String EMPTY_ARRAY = "[]";
    private static final String NULL_LITERAL = "null";
    private static final String UNSERIALIZABLE_PLACEHOLDER = "[unserializable]";
    private static final String[] SENSITIVE_FIELDS = {"password", "pwd", "token", "secret", "credential"};
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private SensitiveDataUtils() {
    }

    /**
     * 将参数数组序列化为脱敏后的 JSON 数组字符串。
     *
     * @param args 方法参数数组
     * @return 脱敏后的 JSON 字符串
     */
    public static String serializeArgs(Object[] args) {
        return serializeArgs(args, null);
    }

    /**
     * 将参数数组序列化为脱敏后的 JSON 数组字符串，并整体脱敏指定下标的位置参数。
     *
     * @param args              方法参数数组
     * @param sensitiveArgIndex 需要整体脱敏的参数下标（从 0 开始），可为 null
     * @return 脱敏后的 JSON 字符串
     */
    public static String serializeArgs(Object[] args, int[] sensitiveArgIndex) {
        if (args == null || args.length == 0) {
            return EMPTY_ARRAY;
        }
        Set<Integer> maskedIndexes = new HashSet<>();
        if (sensitiveArgIndex != null) {
            for (int index : sensitiveArgIndex) {
                maskedIndexes.add(index);
            }
        }
        List<JsonNode> nodes = new ArrayList<>(args.length);
        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            if (arg == null || isSkipType(arg)) {
                continue;
            }
            try {
                if (maskedIndexes.contains(i)) {
                    nodes.add(OBJECT_MAPPER.getNodeFactory().textNode(MASK));
                } else {
                    nodes.add(maskSensitive(OBJECT_MAPPER.valueToTree(arg)));
                }
            } catch (Exception e) {
                log.warn("日志参数序列化失败，已使用占位符代替", e);
                nodes.add(OBJECT_MAPPER.getNodeFactory().textNode(UNSERIALIZABLE_PLACEHOLDER));
            }
        }
        return writeAsString(nodes);
    }

    /**
     * 对单个返回值序列化并脱敏。
     *
     * @param result 方法返回值
     * @return 脱敏后的 JSON 字符串
     */
    public static String serializeResult(Object result) {
        if (result == null || isSkipType(result)) {
            return NULL_LITERAL;
        }
        try {
            return writeAsString(maskSensitive(OBJECT_MAPPER.valueToTree(result)));
        } catch (Exception e) {
            log.warn("日志结果序列化失败，已使用占位符代替", e);
            return UNSERIALIZABLE_PLACEHOLDER;
        }
    }

    private static String writeAsString(List<JsonNode> nodes) {
        try {
            return OBJECT_MAPPER.writeValueAsString(nodes);
        } catch (Exception e) {
            log.warn("日志参数数组序列化失败", e);
            return EMPTY_ARRAY;
        }
    }

    private static String writeAsString(JsonNode node) {
        try {
            return OBJECT_MAPPER.writeValueAsString(node);
        } catch (Exception e) {
            log.warn("日志结果节点序列化失败", e);
            return NULL_LITERAL;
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
