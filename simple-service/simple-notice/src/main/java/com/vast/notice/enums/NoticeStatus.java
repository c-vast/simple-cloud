package com.vast.notice.enums;

import java.util.Arrays;

/**
 * 公告生命周期状态。
 */
public enum NoticeStatus {

    DRAFT("DRAFT", "草稿"),
    SCHEDULED("SCHEDULED", "待发布"),
    PUBLISHED("PUBLISHED", "已发布"),
    REVOKED("REVOKED", "已撤回"),
    EXPIRED("EXPIRED", "已过期");

    private final String code;
    private final String label;

    NoticeStatus(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public static boolean contains(String code) {
        return Arrays.stream(values()).anyMatch(status -> status.code.equals(code));
    }
}
