package com.vast.notice.enums;

import java.util.Arrays;

/**
 * 通知公告分类。
 */
public enum NoticeCategory {

    SYSTEM("SYSTEM", "系统通知"),
    BUSINESS("BUSINESS", "业务通知"),
    MAINTENANCE("MAINTENANCE", "维护公告"),
    SECURITY("SECURITY", "安全提醒"),
    ACTIVITY("ACTIVITY", "活动通知");

    private final String code;
    private final String label;

    NoticeCategory(String code, String label) {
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
        return Arrays.stream(values()).anyMatch(category -> category.code.equals(code));
    }
}
