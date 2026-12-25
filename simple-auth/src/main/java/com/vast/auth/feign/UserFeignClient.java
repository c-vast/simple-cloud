package com.vast.auth.feign;

import com.vast.auth.dto.UserDTO;
import com.vast.auth.feign.fallback.UserFeignFallbackFactory;
import com.vast.common.web.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 用户服务 Feign 客户端。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@FeignClient(name = "simple-user", path = "/user", fallbackFactory = UserFeignFallbackFactory.class)
public interface UserFeignClient {

    /**
     * 根据用户名查询用户信息。
     *
     * @param username 用户名
     * @return 用户查询结果
     */
    @GetMapping("/getUser")
    Result<UserDTO> getUser(@RequestParam("username") String username);
}
