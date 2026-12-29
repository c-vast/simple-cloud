package com.vast.system.vo;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 角色分配请求（为用户分配角色，或为角色分配菜单/部门）。
 */
@Data
public class RoleAssignVO {

    /** 角色ID */
    @NotNull(message = "{validation.role.id.not.null}")
    private Long roleId;

    /** 用户ID列表（分配用户时使用） */
    private List<Long> userIds;

    /** 菜单ID列表（分配菜单/按钮时使用） */
    private List<Long> menuIds;

    /** 部门ID列表（分配数据权限时使用） */
    private List<Long> deptIds;
}
