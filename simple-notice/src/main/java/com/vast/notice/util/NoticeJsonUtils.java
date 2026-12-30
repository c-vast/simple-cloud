package com.vast.notice.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vast.notice.dto.NoticeChannelResult;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 公告 JSON 字段序列化/反序列化工具。
 */
@Slf4j
public final class NoticeJsonUtils {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final TypeReference<List<Long>> LONG_LIST_TYPE = new TypeReference<List<Long>>() {
    };
    private static final TypeReference<List<String>> STRING_LIST_TYPE = new TypeReference<List<String>>() {
    };
    private static final TypeReference<Map<String, NoticeChannelResult>> CHANNEL_RESULT_MAP_TYPE =
            new TypeReference<Map<String, NoticeChannelResult>>() {
            };

    private NoticeJsonUtils() {
    }

    public static String toJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return MAPPER.writeValueAsString(value);
        } catch (Exception e) {
            log.error("序列化公告字段失败", e);
            return null;
        }
    }

    public static List<Long> parseLongList(String json) {
        if (json == null || json.trim().isEmpty()) {
            return new ArrayList<>();
        }
        try {
            List<Long> list = MAPPER.readValue(json, LONG_LIST_TYPE);
            return list == null ? new ArrayList<>() : list;
        } catch (Exception e) {
            log.warn("解析公告目标ID列表失败, json={}", json, e);
            return new ArrayList<>();
        }
    }

    public static List<String> parseStringList(String json) {
        if (json == null || json.trim().isEmpty()) {
            return new ArrayList<>();
        }
        try {
            List<String> list = MAPPER.readValue(json, STRING_LIST_TYPE);
            return list == null ? new ArrayList<>() : list;
        } catch (Exception e) {
            log.warn("解析公告渠道列表失败, json={}", json, e);
            return new ArrayList<>();
        }
    }

    public static Map<String, NoticeChannelResult> parseDeliveryDetail(String json) {
        if (json == null || json.trim().isEmpty()) {
            return new LinkedHashMap<>();
        }
        try {
            Map<String, NoticeChannelResult> map = MAPPER.readValue(json, CHANNEL_RESULT_MAP_TYPE);
            return map == null ? new LinkedHashMap<>() : map;
        } catch (Exception e) {
            log.warn("解析公告推送明细失败, json={}", json, e);
            return new LinkedHashMap<>();
        }
    }

    public static String summarize(String content, int maxLength) {
        if (content == null) {
            return "";
        }
        String plain = content.replaceAll("\\s+", " ").trim();
        return plain.length() <= maxLength ? plain : plain.substring(0, maxLength) + "...";
    }

    public static List<Long> emptyIfNull(List<Long> list) {
        return list == null ? Collections.emptyList() : list;
    }
}
