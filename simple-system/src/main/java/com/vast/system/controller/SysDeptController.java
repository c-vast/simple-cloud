package com.vast.system.controller;

import com.vast.common.annotation.valid.InsertValid;
import com.vast.common.annotation.valid.UpdateValid;
import com.vast.common.web.annotation.DisableOperationLog;
import com.vast.common.web.annotation.OperationLog;
import com.vast.common.web.annotation.RequirePermission;
import com.vast.common.web.result.Result;
import com.vast.common.web.result.ResultWrapper;
import com.vast.system.dto.SysDeptDTO;
import com.vast.system.service.SysDeptService;
import com.vast.system.vo.SysDeptVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "部门管理")
@RestController
@RequestMapping("/sysDept")
public class SysDeptController {

    @Autowired
    private SysDeptService deptService;

    @Operation(summary = "新增部门")
    @RequirePermission("system:dept:save")
    @OperationLog(module = "部门管理", action = "新增部门")
    @PostMapping("/save")
    public Result<Void> save(@RequestBody @Validated(InsertValid.class) SysDeptVO deptVO) {
        deptService.save(deptVO);
        return ResultWrapper.success();
    }

    @Operation(summary = "更新部门")
    @RequirePermission("system:dept:update")
    @OperationLog(module = "部门管理", action = "更新部门")
    @PostMapping("/update")
    public Result<Void> update(@RequestBody @Validated(UpdateValid.class) SysDeptVO deptVO) {
        deptService.update(deptVO);
        return ResultWrapper.success();
    }

    @Operation(summary = "删除部门")
    @RequirePermission("system:dept:remove")
    @OperationLog(module = "部门管理", action = "删除部门")
    @DeleteMapping("/remove")
    public Result<Void> remove(@RequestParam Long id) {
        deptService.remove(id);
        return ResultWrapper.success();
    }

    @Operation(summary = "查询部门")
    @RequirePermission("system:dept:list")
    @GetMapping("/getById")
    public SysDeptDTO getById(@RequestParam Long id) {
        return deptService.getById(id);
    }

    @Operation(summary = "查询部门树")
    @RequirePermission({"system:dept:list", "system:user:list"})
    @GetMapping("/listTree")
    public List<SysDeptDTO> listTree() {
        return deptService.listTree();
    }

    @Operation(summary = "查询指定ID中存在的部门ID（内部服务调用）")
    @DisableOperationLog
    @GetMapping("/listExistingIds")
    public List<Long> listExistingIds(@RequestParam List<Long> ids) {
        return deptService.listExistingIds(ids);
    }
}
