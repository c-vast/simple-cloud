package com.vast.auth.dto;

import com.vast.common.base.dto.BaseDTO;
import lombok.Data;

/**
 * 认证场景用户信息 DTO。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Data
public class UserDTO extends BaseDTO<Long> {
    private String username;
    private String password;
    private String nickname;
    private String email;
    private String mobile;
}
