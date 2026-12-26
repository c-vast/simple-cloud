package com.vast.user.feign;

import com.vast.common.web.result.Result;
import com.vast.user.vo.DeptRoleAssignVO;
import com.vast.user.vo.UserRoleAssignVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 调用 simple-system 权限管理服务，维护用户与角色关联。
 */
@FeignClient(name = "simple-system", contextId = "sysRoleClient", path = "/sysRole")
public interface SysRoleFeignClient {

    @PostMapping("/assignRolesToUser")
    Result<Void> assignRolesToUser(@RequestBody UserRoleAssignVO assignVO);

    @PostMapping("/assignDeptsToRole")
    Result<Void> assignDeptsToRole(@RequestBody DeptRoleAssignVO assignVO);
}
