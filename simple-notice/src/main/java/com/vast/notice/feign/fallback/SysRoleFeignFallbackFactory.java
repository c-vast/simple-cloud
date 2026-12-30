package com.vast.notice.feign.fallback;

import com.vast.common.web.enums.ResultCode;
import com.vast.common.web.result.Result;
import com.vast.common.web.result.ResultWrapper;
import com.vast.notice.feign.SysRoleFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 系统服务角色查询调用失败降级。
 */
@Slf4j
@Component
public class SysRoleFeignFallbackFactory implements FallbackFactory<SysRoleFeignClient> {

    @Override
    public SysRoleFeignClient create(Throwable cause) {
        return roleIds -> {
            log.error("通知公告调用系统服务查询角色用户失败(降级), roleIds={}", roleIds, cause);
            return ResultWrapper.failure(ResultCode.REMOTE_CALL_FAILED, "查询角色关联用户失败");
        };
    }
}
