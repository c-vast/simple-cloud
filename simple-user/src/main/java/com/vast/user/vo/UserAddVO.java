package com.vast.user.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

/**
 * 添加用户请求（复用注册接口的用户信息校验，并携带所属部门及待分配的角色ID列表）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class UserAddVO extends UserVO {

    /** 所属部门ID（添加用户时同步建立用户-部门关联，并为所选角色追加角色-部门关联） */
    private Long deptId;

    /** 角色ID列表（基于权限管理，添加用户时同步建立用户-角色关联） */
    private List<Long> roleIds;
}
