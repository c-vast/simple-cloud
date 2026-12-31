package com.vast.notice.support;

import com.vast.common.web.result.Result;
import com.vast.notice.dto.NoticeUserDTO;
import com.vast.notice.enums.NoticeScopeType;
import com.vast.notice.feign.SysRoleFeignClient;
import com.vast.notice.feign.UserFeignClient;
import com.vast.common.web.exception.BusinessException;
import com.vast.common.web.util.I18nUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 根据公告发布范围解析最终接收用户（仅包含启用状态的真实用户）。
 *
 * <p>跨服务通过 Feign 获取用户联系人与角色关联：simple-user 提供启用用户，
 * simple-system 提供角色-用户关联。
 */
@Slf4j
@Component
public class NoticeTargetResolver {

    @Autowired
    private UserFeignClient userFeignClient;

    @Autowired
    private SysRoleFeignClient sysRoleFeignClient;

    /**
     * 解析目标用户列表。
     *
     * @param scopeType ALL / USER / ROLE / DEPT
     * @param targets   目标ID列表，ALL 时可为空
     * @return 启用状态的目标用户
     */
    public List<NoticeUserDTO> resolve(String scopeType, List<Long> targets) {
        List<NoticeUserDTO> activeUsers = fetchActiveUsers();
        if (activeUsers.isEmpty()) {
            return Collections.emptyList();
        }
        if (NoticeScopeType.ALL.getCode().equals(scopeType)) {
            return activeUsers;
        }
        if (CollectionUtils.isEmpty(targets)) {
            return Collections.emptyList();
        }
        Set<Long> targetIds = new HashSet<>(targets);
        if (NoticeScopeType.USER.getCode().equals(scopeType)) {
            return activeUsers.stream()
                    .filter(user -> targetIds.contains(user.getId()))
                    .collect(Collectors.toList());
        }
        if (NoticeScopeType.DEPT.getCode().equals(scopeType)) {
            return activeUsers.stream()
                    .filter(user -> user.getDeptId() != null && targetIds.contains(user.getDeptId()))
                    .collect(Collectors.toList());
        }
        if (NoticeScopeType.ROLE.getCode().equals(scopeType)) {
            Result<List<Long>> result = sysRoleFeignClient.listUserIdsByRoleIds(new ArrayList<>(targetIds));
            if (result == null || !Boolean.TRUE.equals(result.getSuccess()) || result.getData() == null) {
                String detail = result == null || result.getMessage() == null
                        ? "" : I18nUtils.msg("common.message.separator") + result.getMessage();
                throw new BusinessException(I18nUtils.msg("notice.feign.role.failed") + detail);
            }
            Set<Long> roleUserIds = new HashSet<>(result.getData());
            if (roleUserIds.isEmpty()) {
                return Collections.emptyList();
            }
            return activeUsers.stream()
                    .filter(user -> roleUserIds.contains(user.getId()))
                    .collect(Collectors.toList());
        }
        return new ArrayList<>();
    }

    /**
     * 从 simple-user 获取全部启用用户联系人（不脱敏）。
     */
    public List<NoticeUserDTO> fetchActiveUsers() {
        try {
            Result<List<NoticeUserDTO>> result = userFeignClient.listNoticeUsers();
            if (result == null || !Boolean.TRUE.equals(result.getSuccess()) || result.getData() == null) {
                String detail = result == null || result.getMessage() == null
                        ? "" : I18nUtils.msg("common.message.separator") + result.getMessage();
                throw new BusinessException(I18nUtils.msg("notice.feign.user.failed") + detail);
            }
            return result.getData();
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用用户服务获取联系人异常", e);
            throw new BusinessException(I18nUtils.msg("notice.feign.user.failed"));
        }
    }
}
