package com.vast.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.vast.common.base.entity.BaseDO;
import lombok.Data;

/**
 * 角色-菜单（含按钮）关联。
 */
@Data
@TableName("t_sys_role_menu")
public class SysRoleMenuDO extends BaseDO<Long, SysRoleMenuDO> {

    /** 角色ID */
    private Long roleId;

    /** 菜单ID */
    private Long menuId;
}
