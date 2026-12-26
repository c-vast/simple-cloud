package com.vast.system.vo;

import lombok.Data;

import java.util.List;

/**
 * 按角色追加部门关联请求（内部服务调用，为指定角色追加同一部门的数据权限关联）。
 */
@Data
public class DeptRoleAssignVO {

    /** 角色ID列表 */
    private List<Long> roleIds;

    /** 部门ID */
    private Long deptId;
}
