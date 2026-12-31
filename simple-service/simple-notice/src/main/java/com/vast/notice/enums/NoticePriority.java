package com.vast.notice.enums;

/**
 * 通知公告优先级，数值越小优先级越高。
 */
public enum NoticePriority {

    URGENT(1, "紧急"),
    IMPORTANT(2, "重要"),
    NORMAL(3, "普通"),
    LOW(4, "低");

    private final int code;
    private final String label;

    NoticePriority(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public static boolean contains(Integer code) {
        return code != null && java.util.Arrays.stream(values()).anyMatch(priority -> priority.code == code);
    }
}
