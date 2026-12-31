package com.vast.user.dto;

import com.vast.common.base.dto.BaseDTO;
import com.vast.common.web.annotation.Sensitive;
import com.vast.common.web.enums.SensitiveType;
import lombok.Data;

@Data
public class UserDTO extends BaseDTO<Long> {
    private String username;
    private String password;
    private String nickname;
    @Sensitive(type = SensitiveType.EMAIL)
    private String email;
    @Sensitive(type = SensitiveType.PHONE)
    private String mobile;
    private Long deptId;
    private Long avatarFileId;
    /** 头像访问路径：/api/users/user/avatar/{userId}?fileId={avatarFileId} */
    private String avatarUrl;
}
