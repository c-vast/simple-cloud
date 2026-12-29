package com.vast.system.controller;

import com.vast.common.annotation.valid.InsertValid;
import com.vast.common.annotation.valid.UpdateValid;
import com.vast.common.web.annotation.OperationLog;
import com.vast.common.web.annotation.RequirePermission;
import com.vast.common.web.result.Result;
import com.vast.common.web.result.ResultWrapper;
import com.vast.common.web.util.I18nUtils;
import com.vast.system.dto.SysDictDTO;
import com.vast.system.service.SysDictService;
import com.vast.system.vo.SysDictVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

import java.util.List;
import java.util.Map;

/**
 * 字典管理接口控制器。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Tag(name = "字典管理")
@RestController
@RequestMapping("/sysDict")
public class SysDictController {

    @Autowired
    private SysDictService sysDictService;

    @Operation(summary = "翻译")
    @RequirePermission("system:dict:translate")
    @PostMapping("/translate")
    public Result<String> translate(@RequestParam String dictType, @RequestParam String code) {
        return ResultWrapper.success(I18nUtils.msg("system.dict.translate.success"), sysDictService.translate(dictType, code));
    }

    @Operation(summary = "新增字典")
    @RequirePermission("system:dict:save")
    @OperationLog(module = "字典管理", action = "新增字典")
    @PostMapping("/save")
    public Result<Void> save(@RequestBody @Validated(InsertValid.class) SysDictVO dictVO) {
        sysDictService.save(dictVO);
        return ResultWrapper.success();
    }

    @Operation(summary = "更新字典")
    @RequirePermission("system:dict:update")
    @OperationLog(module = "字典管理", action = "更新字典")
    @PostMapping("/update")
    public Result<Void> update(@RequestBody @Validated(UpdateValid.class) SysDictVO dictVO) {
        sysDictService.update(dictVO);
        return ResultWrapper.success();
    }

    @Operation(summary = "删除字典")
    @RequirePermission("system:dict:remove")
    @OperationLog(module = "字典管理", action = "删除字典")
    @DeleteMapping("/remove")
    public Result<Void> remove(@RequestParam Long id) {
        sysDictService.remove(id);
        return ResultWrapper.success();
    }

    @Operation(summary = "批量新增字典")
    @RequirePermission("system:dict:save")
    @OperationLog(module = "字典管理", action = "批量新增字典")
    @PostMapping("/batchSave")
    public Result<Void> batchSave(@Validated @RequestBody List<@Valid SysDictVO> dictVOList) {
        sysDictService.batchSave(dictVOList);
        return ResultWrapper.success();
    }

    @Operation(summary = "按ID查询字典")
    @GetMapping("/getById")
    public SysDictDTO getById(@RequestParam Long id) {
        return sysDictService.getById(id);
    }

    @Operation(summary = "查询全部字典")
    @GetMapping("/listAll")
    public List<SysDictDTO> listAll() {
        return sysDictService.listAll();
    }

    @Operation(summary = "按类型查询字典")
    @GetMapping("/listByType")
    public List<SysDictDTO> listByType(@RequestParam String dictType) {
        return sysDictService.listByType(dictType);
    }

    @Operation(summary = "按类型分组查询全部字典")
    @GetMapping("/listGroupByType")
    public Map<String, List<SysDictDTO>> listGroupByType() {
        return sysDictService.listGroupByType();
    }

    @Operation(summary = "刷新指定类型字典缓存")
    @RequirePermission("system:dict:refresh")
    @OperationLog(module = "字典管理", action = "刷新指定类型字典缓存")
    @PostMapping("/refreshCache")
    public Result<Void> refreshCache(@RequestParam String dictType) {
        sysDictService.refreshCache(dictType);
        return ResultWrapper.success();
    }

    @Operation(summary = "刷新全部字典缓存")
    @RequirePermission("system:dict:refresh")
    @OperationLog(module = "字典管理", action = "刷新全部字典缓存")
    @PostMapping("/refreshAllCache")
    public Result<Void> refreshAllCache() {
        sysDictService.refreshAllCache();
        return ResultWrapper.success();
    }
}
