package com.vast.system.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户权限聚合结果，供前端渲染菜单与按钮鉴权使用。
 */
@Data
public class UserPermissionDTO {

    /** 用户ID */
    private Long userId;

    /** 用户拥有的角色编码列表 */
    private List<String> roleCodes = new ArrayList<>();

    /** 用户拥有的权限标识列表（按钮级） */
    private List<String> permissions = new ArrayList<>();

    /** 用户可见的菜单树（已过滤停用的菜单） */
    private List<SysMenuDTO> menus = new ArrayList<>();
}
