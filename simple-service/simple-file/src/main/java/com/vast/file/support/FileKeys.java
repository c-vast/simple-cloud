package com.vast.file.support;

import cn.hutool.core.util.StrUtil;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 对象 key 与文件名处理工具。
 */
public final class FileKeys {

    private static final DateTimeFormatter DATE_PATH = DateTimeFormatter.ofPattern("yyyy/MM/dd");
    private static final String DEFAULT_CONTENT_TYPE = "application/octet-stream";

    private FileKeys() {
    }

    /** 生成最终文件对象 key：files/yyyy/MM/dd/{fileId}-{文件名} */
    public static String buildObjectKey(long fileId, String originalName) {
        String datePath = LocalDate.now().format(DATE_PATH);
        return "files/" + datePath + "/" + fileId + "-" + sanitizeFileName(originalName);
    }

    /** 生成临时分片对象 key */
    public static String buildPartKey(String tempPrefix, int partNumber) {
        return tempPrefix + partNumber + ".part";
    }

    /** 去除路径分隔符与控制字符，避免对象 key 注入 */
    public static String sanitizeFileName(String fileName) {
        if (StrUtil.isBlank(fileName)) {
            return "unnamed";
        }
        String name = fileName.replace('\\', '/');
        int idx = name.lastIndexOf('/');
        if (idx >= 0) {
            name = name.substring(idx + 1);
        }
        name = name.replaceAll("[\\r\\n\\t\\x00-\\x1F]", "_").trim();
        if (name.isEmpty() || ".".equals(name) || "..".equals(name)) {
            return "unnamed";
        }
        return name;
    }

    public static String normalizeContentType(String contentType) {
        return StrUtil.isBlank(contentType) ? DEFAULT_CONTENT_TYPE : contentType.trim();
    }
}
