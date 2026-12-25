package com.vast.user.vo;

import lombok.Data;

import java.util.List;

/**
 * 按用户分配角色请求（供 Feign 调用 simple-system）。
 */
@Data
public class UserRoleAssignVO {

    /** 用户ID */
    private Long userId;

    /** 角色ID列表 */
    private List<Long> roleIds;
}
