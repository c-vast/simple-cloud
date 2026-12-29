package com.vast.auth.feign.fallback;

import com.vast.auth.feign.UserFeignClient;
import com.vast.common.web.enums.ResultCode;
import com.vast.common.web.result.ResultWrapper;
import com.vast.common.web.util.I18nUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * 用户服务降级：认证场景必须 fail-close（拒绝登录），绝不 fail-open。
 */
@Slf4j
@Component
public class UserFeignFallbackFactory implements FallbackFactory<UserFeignClient> {

    @Override
    public UserFeignClient create(Throwable cause) {
        return username -> {
            log.error("调用用户服务失败(降级), username={}", username, cause);
            return ResultWrapper.failure(ResultCode.REMOTE_CALL_FAILED, I18nUtils.msg("auth.feign.unavailable"));
        };
    }
}
