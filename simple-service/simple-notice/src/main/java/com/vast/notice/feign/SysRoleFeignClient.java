package com.vast.notice.feign;

import com.vast.common.web.result.Result;
import com.vast.notice.feign.fallback.SysRoleFeignFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 调用 simple-system 按角色解析用户ID。
 */
@FeignClient(name = "simple-system", path = "/sysRole", fallbackFactory = SysRoleFeignFallbackFactory.class)
public interface SysRoleFeignClient {

    @GetMapping("/listUserIdsByRoleIds")
    Result<List<Long>> listUserIdsByRoleIds(@RequestParam("roleIds") List<Long> roleIds);
}
