package com.vast.notice.vo;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 单个公告分类的用户订阅偏好（category="*" 表示全局默认偏好）。
 */
@Data
public class NoticeSubscriptionVO {

    @NotBlank(message = "{validation.notice.category.not.blank}")
    private String category;
    private Boolean enabled;
    private Boolean inApp;
    private Boolean email;
    private Boolean sms;
}
