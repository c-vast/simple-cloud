package com.vast.user.feign;

import com.vast.common.web.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 调用 simple-system 部门管理服务，校验用户所属部门。
 */
@FeignClient(name = "simple-system", contextId = "sysDeptClient", path = "/sysDept")
public interface SysDeptFeignClient {

    /**
     * 查询指定ID中实际存在的部门ID列表。
     */
    @GetMapping("/listExistingIds")
    Result<List<Long>> listExistingIds(@RequestParam("ids") List<Long> ids);
}
