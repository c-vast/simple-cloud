package com.vast.system.feign;

import com.vast.common.web.result.Result;
import com.vast.system.dto.UserDTO;
import com.vast.system.feign.fallback.UserFeignFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 调用 simple-user 服务获取用户信息。
 */
@FeignClient(name = "simple-user", path = "/user", fallbackFactory = UserFeignFallbackFactory.class)
public interface UserFeignClient {

    @GetMapping("/getUserById")
    Result<UserDTO> getUserById(@RequestParam("id") Long id);

    @GetMapping("/listUsersByIds")
    Result<List<UserDTO>> listUsersByIds(@RequestParam("ids") List<Long> ids);

    @PostMapping("/clearDept")
    Result<Void> clearDept(@RequestParam("deptId") Long deptId);
}
