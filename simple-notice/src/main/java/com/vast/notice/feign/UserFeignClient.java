package com.vast.notice.feign;

import com.vast.common.web.result.Result;
import com.vast.notice.dto.NoticeUserDTO;
import com.vast.notice.feign.fallback.UserFeignFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * 调用 simple-user 获取启用用户联系人（内部推送使用）。
 */
@FeignClient(name = "simple-user", path = "/user", fallbackFactory = UserFeignFallbackFactory.class)
public interface UserFeignClient {

    @GetMapping("/listNoticeUsers")
    Result<List<NoticeUserDTO>> listNoticeUsers();
}
