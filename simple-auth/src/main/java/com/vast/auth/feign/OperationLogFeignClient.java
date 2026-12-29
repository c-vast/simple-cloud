package com.vast.auth.feign;

import com.vast.common.web.audit.OperationLogRecord;
import com.vast.common.web.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 与 simple-system 交互：上报登录等鉴权审计日志，统一落库到 simple_sys.t_sys_operation_log。
 */
@FeignClient(name = "simple-system", contextId = "operationLogClient", path = "/sysOperationLog")
public interface OperationLogFeignClient {

    @PostMapping("/report")
    Result<Void> report(@RequestBody OperationLogRecord record);
}
