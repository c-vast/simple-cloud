package com.vast.notice.feign;

import com.vast.common.web.audit.OperationLogRecord;
import com.vast.common.web.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 向 simple-system 上报操作审计日志。
 */
@FeignClient(name = "simple-system", contextId = "noticeOperationLogClient", path = "/sysOperationLog")
public interface OperationLogFeignClient {

    @PostMapping("/report")
    Result<Void> report(@RequestBody OperationLogRecord record);
}
