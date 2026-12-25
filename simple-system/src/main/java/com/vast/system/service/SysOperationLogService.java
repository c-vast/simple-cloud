package com.vast.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vast.common.web.audit.OperationLogQueryVO;
import com.vast.common.web.audit.OperationLogRecord;
import com.vast.system.vo.OperationLogExcelVO;

import java.util.List;

public interface SysOperationLogService {

    /** 保存单条审计日志（供本地切面与 Feign 上报共用） */
    void save(OperationLogRecord record);

    /** 按条件分页查询审计日志 */
    Page<OperationLogRecord> listOperationLogs(OperationLogQueryVO queryVO);

    /** 按条件导出审计日志（最多导出上限条，防止大文件 OOM） */
    List<OperationLogExcelVO> exportOperationLogs(OperationLogQueryVO queryVO);

    /** 清理指定天数之前的审计日志，返回删除条数 */
    int cleanExpired(int retentionDays);
}
