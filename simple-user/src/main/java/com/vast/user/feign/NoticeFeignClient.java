package com.vast.user.feign;

import com.vast.common.web.result.Result;
import com.vast.user.vo.RegistrationMessageVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 调用 simple-notice 推送注册成功邮件或短信。
 */
@FeignClient(name = "simple-notice", contextId = "userNoticeClient", path = "/notice")
public interface NoticeFeignClient {

    @PostMapping("/sendRegistrationMessage")
    Result<Void> sendRegistrationMessage(@RequestBody RegistrationMessageVO message);
}
