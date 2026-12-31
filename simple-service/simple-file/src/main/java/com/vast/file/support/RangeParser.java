package com.vast.file.support;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * HTTP Range 请求头解析（仅支持单区间 bytes=start-end / bytes=start- / bytes=-suffix）。
 */
public final class RangeParser {

    private static final String PREFIX = "bytes=";

    private RangeParser() {
    }

    /**
     * @param rangeHeader Range 请求头，为空表示全量下载
     * @param totalSize   对象总大小
     * @return 解析后的区间；无 Range 头时返回 null
     * @throws IllegalArgumentException 格式非法或区间不满足时抛出
     */
    public static Range parse(String rangeHeader, long totalSize) {
        if (rangeHeader == null || rangeHeader.trim().isEmpty()) {
            return null;
        }
        String value = rangeHeader.trim();
        if (!value.startsWith(PREFIX)) {
            throw new IllegalArgumentException("仅支持 bytes 单位的 Range 请求");
        }
        String spec = value.substring(PREFIX.length()).trim();
        if (spec.isEmpty() || spec.contains(",")) {
            throw new IllegalArgumentException("不支持的 Range 区间格式");
        }
        String[] parts = spec.split("-", -1);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Range 区间格式错误");
        }
        if (totalSize <= 0) {
            throw new IllegalArgumentException("空文件不支持 Range 下载");
        }
        String startText = parts[0].trim();
        String endText = parts[1].trim();
        if (startText.isEmpty() && endText.isEmpty()) {
            throw new IllegalArgumentException("Range 区间为空");
        }
        long start;
        long end;
        if (startText.isEmpty()) {
            long suffix = parseLong(endText);
            if (suffix <= 0) {
                throw new IllegalArgumentException("Range 后缀长度必须大于 0");
            }
            start = Math.max(0, totalSize - suffix);
            end = totalSize - 1;
        } else {
            start = parseLong(startText);
            if (start < 0 || start >= totalSize) {
                throw new IllegalArgumentException("Range 起始位置超出文件范围");
            }
            end = endText.isEmpty() ? totalSize - 1 : Math.min(parseLong(endText), totalSize - 1);
            if (end < start) {
                throw new IllegalArgumentException("Range 结束位置小于起始位置");
            }
        }
        return new Range(start, end);
    }

    private static long parseLong(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Range 区间包含非法数字: " + value);
        }
    }

    @Data
    @AllArgsConstructor
    public static class Range {
        private long start;
        private long end;
    }
}
