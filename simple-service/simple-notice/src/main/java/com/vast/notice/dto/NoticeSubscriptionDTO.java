package com.vast.notice.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户对某类公告的订阅偏好视图。
 */
@Data
public class NoticeSubscriptionDTO implements Serializable {

    private String category;
    private String categoryLabel;
    private boolean enabled;
    private boolean inApp;
    private boolean email;
    private boolean sms;
    /** CUSTOM：用户显式配置；DEFAULT：系统默认偏好 */
    private String source;
}
