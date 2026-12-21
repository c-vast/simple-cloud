package com.vast.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.vast.common.base.entity.BaseDO;
import lombok.Data;

/**
 * 用户-角色关联。用户来源于 simple-user 服务，此处仅存 userId。
 */
@Data
@TableName("t_sys_user_role")
public class SysUserRoleDO extends BaseDO<Long, SysUserRoleDO> {

    /** 用户ID（simple-user 的用户主键） */
    private Long userId;

    /** 角色ID */
    private Long roleId;
}
