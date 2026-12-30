package com.vast.user.vo;

import lombok.Data;

/**
 * 注册成功通知消息（发送至 simple-notice）。
 */
@Data
public class RegistrationMessageVO {

    private Long userId;
    private String username;
    private String nickname;
    private String email;
    private String mobile;
}
