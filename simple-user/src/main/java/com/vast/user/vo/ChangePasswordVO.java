package com.vast.user.vo;

import com.vast.common.annotation.valid.UpdateValid;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 修改密码请求（校验旧密码）。
 */
@Data
public class ChangePasswordVO {

    @NotBlank(message = "{validation.old.password.not.blank}", groups = {UpdateValid.class})
    private String oldPassword;

    @NotBlank(message = "{validation.new.password.not.blank}", groups = {UpdateValid.class})
    private String newPassword;
}
