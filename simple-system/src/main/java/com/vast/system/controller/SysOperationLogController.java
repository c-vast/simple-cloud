package com.vast.system.controller;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vast.common.web.annotation.DisableOperationLog;
import com.vast.common.web.annotation.OperationLog;
import com.vast.common.web.annotation.RequirePermission;
import com.vast.common.web.audit.OperationLogQueryVO;
import com.vast.common.web.audit.OperationLogRecord;
import com.vast.common.web.exception.BusinessException;
import com.vast.common.web.result.Result;
import com.vast.common.web.result.ResultWrapper;
import com.vast.common.web.util.I18nUtils;
import com.vast.system.elasticsearch.OperationLogSearchService;
import com.vast.system.service.SysOperationLogService;
import com.vast.system.vo.OperationLogExcelVO;
import com.vast.system.vo.OperationLogSearchResultVO;
import com.vast.system.vo.OperationLogSearchVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 统一操作审计日志接口。
 * /report 供其他服务经 Feign 上报（内部调用，不加权限注解）；
 * /list 供管理端查询。
 */
@Slf4j
@Tag(name = "操作审计日志")
@RestController
@RequestMapping("/sysOperationLog")
public class SysOperationLogController {

    @Autowired
    private SysOperationLogService operationLogService;

    @Autowired(required = false)
    private OperationLogSearchService operationLogSearchService;

    @Operation(summary = "上报审计日志（内部服务调用）")
    @DisableOperationLog
    @PostMapping("/report")
    public Result<Void> report(@RequestBody OperationLogRecord record) {
        operationLogService.save(record);
        return ResultWrapper.success();
    }

    /**
     * 前端操作日志页面（菜单 3201，组件 system/operationLog/index）查询接口，经网关 /api/systems/sysOperationLog/list 访问。
     * 支持按操作人账号/ID、模块、动作、URI、IP、成败、时间范围组合筛选，示例：
     * ?page=1&size=10&operator=admin&module=用户管理&success=true&startTime=2026-01-01 00:00:00&endTime=2026-12-31 23:59:59
     */
    @Operation(summary = "分页查询操作审计日志", description = "支持按操作人/模块/动作/URI/IP/成败/时间范围筛选")
    @RequirePermission("system:operationLog:list")
    @GetMapping("/list")
    public Page<OperationLogRecord> list(OperationLogQueryVO queryVO) {
        return operationLogService.listOperationLogs(queryVO);
    }

    @Operation(summary = "分页查询操作审计日志（内部服务调用）")
    @PostMapping("/listInternal")
    public Page<OperationLogRecord> listInternal(@RequestBody OperationLogQueryVO queryVO) {
        return operationLogService.listOperationLogs(queryVO);
    }

    /**
     * 全文检索接口，经网关 /api/systems/sysOperationLog/search 访问，示例：
     * ?keyword=删除用户&page=1&size=10&module=用户管理&success=false&startTime=2026-01-01 00:00:00
     */
    @Operation(summary = "Elasticsearch 全文检索操作审计日志",
            description = "关键词匹配操作人/模块/动作/URI/参数/错误原因，可与结构化条件组合筛选并返回高亮片段")
    @RequirePermission("system:operationLog:list")
    @GetMapping("/search")
    public Page<OperationLogSearchResultVO> search(OperationLogSearchVO queryVO) {
        if (operationLogSearchService == null) {
            throw new BusinessException(I18nUtils.msg("system.es.disabled"));
        }
        return operationLogSearchService.search(queryVO);
    }

    @Operation(summary = "同步历史操作审计日志到 Elasticsearch", description = "按保留天数将 MySQL 历史日志批量写入索引")
    @RequirePermission("system:operationLog:list")
    @PostMapping("/sync")
    public Result<Integer> sync(@RequestParam(defaultValue = "90") int days) {
        if (operationLogSearchService == null) {
            throw new BusinessException(I18nUtils.msg("system.es.disabled"));
        }
        return ResultWrapper.success(operationLogSearchService.syncFromDatabase(days));
    }

    @Operation(summary = "导出操作审计日志", description = "按查询条件导出，最多 10000 条")
    @RequirePermission("system:operationLog:export")
    @OperationLog(module = "操作日志", action = "导出操作日志")
    @GetMapping("/export")
    public void export(OperationLogQueryVO queryVO, HttpServletResponse response) throws IOException {
        List<OperationLogExcelVO> logs = operationLogService.exportOperationLogs(queryVO);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String fileName = URLEncoder.encode("操作审计日志", StandardCharsets.UTF_8.name()).replaceAll("\\+", "%20");
        response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), OperationLogExcelVO.class)
                .sheet("操作审计日志")
                .doWrite(logs);
    }
}
