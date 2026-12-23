package com.vast.system.audit;

import com.vast.common.web.audit.OperationLogRecord;
import com.vast.common.web.audit.OperationLogStore;
import com.vast.system.service.SysOperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * simple-system 自身切面产生的审计日志，直接落库到 simple_sys.t_sys_operation_log。
 */
@Component
public class SystemDbOperationLogStore implements OperationLogStore {

    @Autowired
    private SysOperationLogService operationLogService;

    @Override
    public void save(OperationLogRecord record) {
        operationLogService.save(record);
    }
}
