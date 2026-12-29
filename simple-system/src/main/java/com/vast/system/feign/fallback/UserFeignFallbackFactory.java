package com.vast.system.feign.fallback;

import com.vast.common.web.enums.ResultCode;
import com.vast.common.web.result.Result;
import com.vast.common.web.result.ResultWrapper;
import com.vast.common.web.util.I18nUtils;
import com.vast.system.dto.UserDTO;
import com.vast.system.feign.UserFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 用户服务调用失败降级：权限数据展示场景 fail-open（返回空），不影响权限配置本身。
 */
@Slf4j
@Component
public class UserFeignFallbackFactory implements FallbackFactory<UserFeignClient> {

    @Override
    public UserFeignClient create(Throwable cause) {
        return new UserFeignClient() {
            @Override
            public Result<UserDTO> getUserById(Long id) {
                log.error("调用用户服务失败(降级), id={}", id, cause);
                return ResultWrapper.failure(ResultCode.REMOTE_CALL_FAILED, I18nUtils.msg("system.feign.user.failed"));
            }

            @Override
            public Result<List<UserDTO>> listUsersByIds(List<Long> ids) {
                log.error("调用用户服务失败(降级), ids={}", ids, cause);
                return ResultWrapper.failure(ResultCode.REMOTE_CALL_FAILED, I18nUtils.msg("system.feign.user.failed"));
            }

            @Override
            public Result<Void> clearDept(Long deptId) {
                log.error("调用用户服务清理部门关联失败(降级), deptId={}", deptId, cause);
                return ResultWrapper.failure(ResultCode.REMOTE_CALL_FAILED, I18nUtils.msg("system.feign.user.clear.dept.failed"));
            }
        };
    }
}
