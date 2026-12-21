package com.vast.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.vast.common.base.entity.BaseDO;
import lombok.Data;

/**
 * 系统菜单（含目录、菜单、按钮三种类型）。
 */
@Data
@TableName("t_sys_menu")
public class SysMenuDO extends BaseDO<Long, SysMenuDO> {

    /** 菜单类型：1-目录，2-菜单，3-按钮 */
    private Integer type;

    /** 父级菜单ID，顶级为0 */
    private Long parentId;

    /** 菜单名称 */
    private String name;

    /** 路由路径 */
    private String path;

    /** 前端组件路径 */
    private String component;

    /** 权限标识，如 system:user:list */
    private String permission;

    /** 菜单图标 */
    private String icon;

    /** 显示顺序 */
    private Integer sortNo;

    /** 是否隐藏：0-显示，1-隐藏 */
    private Integer hidden;

    /** 状态：1-正常，0-停用 */
    private Integer status;
}
