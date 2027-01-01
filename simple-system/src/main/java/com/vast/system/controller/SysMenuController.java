package com.vast.system.controller;

import com.vast.common.annotation.valid.InsertValid;
import com.vast.common.annotation.valid.UpdateValid;
import com.vast.common.web.annotation.OperationLog;
import com.vast.common.web.annotation.RequirePermission;
import com.vast.common.web.result.Result;
import com.vast.common.web.result.ResultWrapper;
import com.vast.system.dto.SysMenuDTO;
import com.vast.system.service.SysMenuService;
import com.vast.system.vo.SysMenuVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "菜单管理")
@RestController
@RequestMapping("/sysMenu")
public class SysMenuController {

    @Autowired
    private SysMenuService menuService;

    @Operation(summary = "新增菜单/按钮")
    @RequirePermission("system:menu:save")
    @OperationLog(module = "菜单管理", action = "新增菜单/按钮")
    @PostMapping("/save")
    public Result<Void> save(@RequestBody @Validated(InsertValid.class) SysMenuVO menuVO) {
        menuService.save(menuVO);
        return ResultWrapper.success();
    }

    @Operation(summary = "更新菜单/按钮")
    @RequirePermission("system:menu:update")
    @OperationLog(module = "菜单管理", action = "更新菜单/按钮")
    @PostMapping("/update")
    public Result<Void> update(@RequestBody @Validated(UpdateValid.class) SysMenuVO menuVO) {
        menuService.update(menuVO);
        return ResultWrapper.success();
    }

    @Operation(summary = "删除菜单/按钮")
    @RequirePermission("system:menu:remove")
    @OperationLog(module = "菜单管理", action = "删除菜单/按钮")
    @DeleteMapping("/remove")
    public Result<Void> remove(@RequestParam Long id) {
        menuService.remove(id);
        return ResultWrapper.success();
    }

    @Operation(summary = "查询菜单")
    @RequirePermission("system:menu:list")
    @GetMapping("/getById")
    public SysMenuDTO getById(@RequestParam Long id) {
        return menuService.getById(id);
    }

    @Operation(summary = "查询菜单树（含按钮）")
    @RequirePermission("system:menu:list")
    @GetMapping("/listTree")
    public List<SysMenuDTO> listTree() {
        return menuService.listTree();
    }

    @Operation(summary = "查询角色已分配的菜单ID")
    @RequirePermission({"system:menu:list", "system:role:list"})
    @GetMapping("/listMenuIdsByRoleId")
    public List<Long> listMenuIdsByRoleId(@RequestParam Long roleId) {
        return menuService.listMenuIdsByRoleId(roleId);
    }
}
