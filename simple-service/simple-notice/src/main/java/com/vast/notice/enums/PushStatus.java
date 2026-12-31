package com.vast.notice.enums;

/**
 * 单条公告对单个用户的推送状态。
 */
public enum PushStatus {

    PENDING(0, "待推送"),
    SUCCESS(1, "推送成功"),
    FAILED(2, "推送失败待重试"),
    /** 用户订阅偏好关闭了公告对应渠道，无需推送 */
    SKIPPED(3, "按订阅偏好跳过"),
    /** 达到最大重试次数仍失败 */
    EXHAUSTED(4, "重试耗尽");

    private final int code;
    private final String label;

    PushStatus(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }
}
