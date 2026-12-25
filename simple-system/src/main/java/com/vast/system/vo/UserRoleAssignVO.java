package com.vast.system.vo;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 按用户分配角色请求（内部服务调用，追加用户-角色关联）。
 */
@Data
public class UserRoleAssignVO {

    /** 用户ID */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /** 角色ID列表 */
    private List<Long> roleIds;
}
