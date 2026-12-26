package com.vast.system.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户信息（由 simple-user 服务提供，权限系统只使用基础字段）。
 */
@Data
public class UserDTO implements Serializable {

    private Long id;
    private String username;
    private String nickname;
    private String email;
    private String mobile;
    private Integer enable;
    private Long deptId;
}
