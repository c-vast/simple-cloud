package com.vast.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.vast.common.base.entity.BaseDO;
import lombok.Data;

/**
 * 系统角色。
 */
@Data
@TableName("t_sys_role")
public class SysRoleDO extends BaseDO<Long, SysRoleDO> {

    /** 角色名称 */
    private String roleName;

    /** 角色编码 */
    private String roleCode;

    /** 显示顺序 */
    private Integer sortNo;

    /** 状态：1-正常，0-停用 */
    private Integer status;

    /** 备注 */
    private String remark;
}
