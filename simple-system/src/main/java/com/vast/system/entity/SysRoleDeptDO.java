package com.vast.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.vast.common.base.entity.BaseDO;
import lombok.Data;

/**
 * 角色-部门关联（用于数据权限控制）。
 */
@Data
@TableName("t_sys_role_dept")
public class SysRoleDeptDO extends BaseDO<Long, SysRoleDeptDO> {

    /** 角色ID */
    private Long roleId;

    /** 部门ID */
    private Long deptId;
}
