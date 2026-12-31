package com.vast.notice.audit;

import com.vast.common.web.audit.OperationLogRecord;
import com.vast.common.web.audit.OperationLogStore;
import com.vast.notice.feign.OperationLogFeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 将 simple-notice 的审计日志经 Feign 上报到 simple-system，统一落库到 simple_sys。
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
