package com.vast.user.vo;

import com.vast.common.annotation.valid.UpdateValid;
import com.vast.common.base.vo.BaseVO;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 修改用户信息请求（不含密码，用户名作为登录凭据不可修改）。
 */
@Data
public class UserUpdateVO extends BaseVO<Long> {

    @NotBlank(message = "昵称不能为空", groups = {UpdateValid.class})
    private String nickname;

    @NotBlank(message = "邮箱不能为空", groups = {UpdateValid.class})
    private String email;

    @NotBlank(message = "手机不能为空", groups = {UpdateValid.class})
    private String mobile;

    private Integer enable;

    /** 所属部门ID */
    private Long deptId;
}
