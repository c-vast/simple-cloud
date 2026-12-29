package com.vast.user.vo;

import com.vast.common.annotation.valid.InsertValid;
import com.vast.common.annotation.valid.UpdateValid;
import com.vast.common.base.vo.BaseVO;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class UserVO extends BaseVO<Long> {
    @NotBlank(message = "{validation.username.not.blank}",groups = {UpdateValid.class, InsertValid.class})
    private String username;
    @NotBlank(message = "{validation.password.not.blank}",groups = {UpdateValid.class, InsertValid.class})
    private String password;
    @NotBlank(message = "{validation.nickname.not.blank}",groups = {UpdateValid.class, InsertValid.class})
    private String nickname;
    @NotBlank(message = "{validation.email.not.blank}",groups = {UpdateValid.class, InsertValid.class})
    private String email;
    @NotBlank(message = "{validation.mobile.not.blank}",groups = {UpdateValid.class, InsertValid.class})
    private String mobile;
}
