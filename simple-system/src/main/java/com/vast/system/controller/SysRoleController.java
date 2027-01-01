package com.vast.system.controller;

import com.vast.common.annotation.valid.InsertValid;
import com.vast.common.annotation.valid.UpdateValid;
import com.vast.common.web.annotation.DisableOperationLog;
import com.vast.common.web.annotation.OperationLog;
import com.vast.common.web.annotation.RequirePermission;
import com.vast.common.web.result.Result;
import com.vast.common.web.result.ResultWrapper;
import com.vast.system.dto.SysRoleDTO;
import com.vast.system.dto.UserDTO;
import com.vast.system.service.SysRoleService;
import com.vast.system.vo.DeptRoleAssignVO;
import com.vast.system.vo.RoleAssignVO;
import com.vast.system.vo.SysRoleVO;
import com.vast.system.vo.UserRoleAssignVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "角色管理")
@RestController
@RequestMapping("/sysRole")
public class SysRoleController {

    @Autowired
    private SysRoleService roleService;

    @Operation(summary = "新增角色")
    @RequirePermission("system:role:save")
    @OperationLog(module = "角色管理", action = "新增角色")
    @PostMapping("/save")
    public Result<Void> save(@RequestBody @Validated(InsertValid.class) SysRoleVO roleVO) {
        roleService.save(roleVO);
        return ResultWrapper.success();
    }

    @Operation(summary = "更新角色")
    @RequirePermission("system:role:update")
    @OperationLog(module = "角色管理", action = "更新角色")
    @PostMapping("/update")
    public Result<Void> update(@RequestBody @Validated(UpdateValid.class) SysRoleVO roleVO) {
        roleService.update(roleVO);
        return ResultWrapper.success();
    }

    @Operation(summary = "删除角色")
    @RequirePermission("system:role:remove")
    @OperationLog(module = "角色管理", action = "删除角色")
    @DeleteMapping("/remove")
    public Result<Void> remove(@RequestParam Long id) {
        roleService.remove(id);
        return ResultWrapper.success();
    }

    @Operation(summary = "查询角色")
    @RequirePermission("system:role:list")
    @GetMapping("/getById")
    public SysRoleDTO getById(@RequestParam Long id) {
        return roleService.getById(id);
    }

    @Operation(summary = "查询全部角色")
    @RequirePermission({"system:role:list", "system:user:list"})
    @GetMapping("/listAll")
    public List<SysRoleDTO> listAll() {
        return roleService.listAll();
    }

    @Operation(summary = "查询用户已分配的角色")
    @RequirePermission({"system:role:list", "system:user:list"})
    @GetMapping("/listRolesByUserId")
    public List<SysRoleDTO> listRolesByUserId(@RequestParam Long userId) {
        return roleService.listRolesByUserId(userId);
    }

    @Operation(summary = "查询角色已分配的用户")
    @RequirePermission("system:role:list")
    @GetMapping("/listUsersByRoleId")
    public List<UserDTO> listUsersByRoleId(@RequestParam Long roleId) {
        return roleService.listUsersByRoleId(roleId);
    }

    @Operation(summary = "按角色ID列表查询关联用户ID（内部服务调用）")
    @DisableOperationLog
    @GetMapping("/listUserIdsByRoleIds")
    public Result<List<Long>> listUserIdsByRoleIds(@RequestParam List<Long> roleIds) {
        return ResultWrapper.success(roleService.listUserIdsByRoleIds(roleIds));
    }

    @Operation(summary = "给用户分配角色")
    @RequirePermission({"system:role:update", "system:role:assignUsers"})
    @OperationLog(module = "角色管理", action = "给用户分配角色")
    @PostMapping("/assignUsers")
    public Result<Void> assignUsers(@RequestBody RoleAssignVO assignVO) {
        roleService.assignUsers(assignVO);
        return ResultWrapper.success();
    }

    @Operation(summary = "按用户追加角色关联（内部服务调用）")
    @DisableOperationLog
    @PostMapping("/assignRolesToUser")
    public Result<Void> assignRolesToUser(@RequestBody @Validated UserRoleAssignVO assignVO) {
        roleService.assignRolesToUser(assignVO);
        return ResultWrapper.success();
    }

    @Operation(summary = "给角色分配菜单/按钮")
    @RequirePermission({"system:role:update", "system:role:assignMenus"})
    @OperationLog(module = "角色管理", action = "给角色分配菜单/按钮")
    @PostMapping("/assignMenus")
    public Result<Void> assignMenus(@RequestBody RoleAssignVO assignVO) {
        roleService.assignMenus(assignVO);
        return ResultWrapper.success();
    }

    @Operation(summary = "查询角色已分配的菜单ID")
    @RequirePermission({"system:role:list", "system:menu:list"})
    @GetMapping("/listMenuIdsByRoleId")
    public List<Long> listMenuIdsByRoleId(@RequestParam Long roleId) {
        return roleService.listMenuIdsByRoleId(roleId);
    }

    @Operation(summary = "给角色分配数据权限部门")
    @RequirePermission({"system:role:update", "system:role:assignDepts"})
    @OperationLog(module = "角色管理", action = "给角色分配数据权限部门")
    @PostMapping("/assignDepts")
    public Result<Void> assignDepts(@RequestBody RoleAssignVO assignVO) {
        roleService.assignDepts(assignVO);
        return ResultWrapper.success();
    }

    @Operation(summary = "查询角色已分配的部门ID")
    @RequirePermission({"system:role:list", "system:dept:list"})
    @GetMapping("/listDeptIdsByRoleId")
    public List<Long> listDeptIdsByRoleId(@RequestParam Long roleId) {
        return roleService.listDeptIdsByRoleId(roleId);
    }

    @Operation(summary = "按角色追加部门关联（内部服务调用）")
    @DisableOperationLog
    @PostMapping("/assignDeptsToRole")
    public Result<Void> assignDeptsToRole(@RequestBody DeptRoleAssignVO assignVO) {
        roleService.assignDeptsToRole(assignVO);
        return ResultWrapper.success();
    }
}
