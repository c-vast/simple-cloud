package com.vast.user.audit;

import com.vast.common.web.audit.OperationLogRecord;
import com.vast.common.web.audit.OperationLogStore;
import com.vast.user.feign.OperationLogFeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 将 simple-user 的审计日志经 Feign 上报到 simple-system，统一落库到 simple_sys。
 * 上报失败由切面异步任务的异常捕获兜底，不影响业务主流程。
 */
@Component
public class RemoteOperationLogStore implements OperationLogStore {

    @Autowired
    private OperationLogFeignClient operationLogFeignClient;

    @Override
    public void save(OperationLogRecord record) {
        if (record == null) {
            return;
        }
        operationLogFeignClient.report(record);
    }
}
