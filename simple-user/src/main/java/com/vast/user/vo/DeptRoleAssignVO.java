package com.vast.user.vo;

import lombok.Data;

import java.util.List;

/**
 * 按角色追加部门关联请求（供 Feign 调用 simple-system）。
 */
@Data
public class DeptRoleAssignVO {

    /** 角色ID列表 */
    private List<Long> roleIds;

    /** 部门ID */
    private Long deptId;
}
