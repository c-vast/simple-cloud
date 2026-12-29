package com.vast.user.vo;

import com.vast.common.annotation.valid.UpdateValid;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 管理员重置指定用户密码请求（无需旧密码）。
 */
@Data
public class ResetPasswordVO {

    @NotNull(message = "{validation.user.id.not.null}", groups = {UpdateValid.class})
    private Long userId;

    @NotBlank(message = "{validation.new.password.not.blank}", groups = {UpdateValid.class})
    private String newPassword;
}
