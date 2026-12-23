package com.vast.user.vo;

import com.vast.common.annotation.valid.UpdateValid;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 修改密码请求（校验旧密码）。
 */
@Data
public class ChangePasswordVO {

    @NotBlank(message = "旧密码不能为空", groups = {UpdateValid.class})
    private String oldPassword;

    @NotBlank(message = "新密码不能为空", groups = {UpdateValid.class})
    private String newPassword;
}
