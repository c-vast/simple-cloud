package com.vast.notice.vo;

import com.vast.common.annotation.valid.InsertValid;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 用户创建成功后的注册通知消息（由 simple-user 内部调用传入）。
 */
@Data
public class RegistrationMessageVO {

    private Long userId;

    @NotBlank(message = "{validation.notice.registration.username.not.blank}", groups = {InsertValid.class})
    private String username;

    private String nickname;

    private String email;

    private String mobile;
}
