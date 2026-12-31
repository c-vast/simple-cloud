package com.vast.notice.feign.fallback;

import com.vast.common.web.enums.ResultCode;
import com.vast.common.web.result.Result;
import com.vast.common.web.result.ResultWrapper;
import com.vast.common.web.util.I18nUtils;
import com.vast.notice.dto.NoticeUserDTO;
import com.vast.notice.feign.UserFeignClient;
import org.springframework.cloud.openfeign.FallbackFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 用户服务调用失败降级。
 */
@Slf4j
@Component
public class UserFeignFallbackFactory implements FallbackFactory<UserFeignClient> {

    @Override
    public UserFeignClient create(Throwable cause) {
        return () -> {
            log.error("通知公告调用用户服务失败(降级)", cause);
            return ResultWrapper.failure(ResultCode.REMOTE_CALL_FAILED, I18nUtils.msg("notice.feign.user.failed"));
        };
    }
}
