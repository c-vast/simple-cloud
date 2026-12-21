package com.vast.system.service;

import com.vast.system.dto.UserPermissionDTO;

public interface SysPermissionService {

    /**
     * 聚合用户的权限数据（角色编码 + 菜单树 + 权限标识）。
     *
     * @param userId simple-user 的用户ID
     * @return 用户权限聚合结果
     */
    UserPermissionDTO getUserPermissions(Long userId);
}
