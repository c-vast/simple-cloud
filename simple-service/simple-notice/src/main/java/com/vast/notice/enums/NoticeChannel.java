package com.vast.notice.enums;

import java.util.Arrays;

/**
 * 公告推送渠道。
 */
public enum NoticeChannel {

    IN_APP("IN_APP", "站内消息"),
    EMAIL("EMAIL", "邮件"),
    SMS("SMS", "短信");

    private final String code;
    private final String label;

    NoticeChannel(String code, String label) {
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
        return Arrays.stream(values()).anyMatch(channel -> channel.code.equals(code));
    }
}
