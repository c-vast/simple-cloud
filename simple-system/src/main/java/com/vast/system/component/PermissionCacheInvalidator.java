package com.vast.system.component;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vast.common.constant.CacheConstants;
import com.vast.common.redis.component.RedisOperator;
import com.vast.system.entity.SysUserRoleDO;
import com.vast.system.mapper.SysUserRoleMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 权限缓存失效器：权限数据变更时，主动删除网关 Redis 中对应的用户权限缓存。
 */
@Slf4j
@Component
public class PermissionCacheInvalidator {

    @Autowired
    private RedisOperator redisOperator;
    @Autowired
    private SysUserRoleMapper userRoleMapper;

    /**
     * 失效指定角色相关的所有用户权限缓存。可追加额外用户（如被移除的用户）。
     *
     * <p>在角色菜单/部门分配、角色删除、角色用户分配变更时调用，覆盖变更前后
     * 持有该角色的用户，确保缓存即时失效。
     */
    public void invalidateByRoleId(Long roleId, Collection<Long> extraUserIds) {
        Set<Long> userIds = listUserIdsByRoleId(roleId);
        if (!CollectionUtils.isEmpty(extraUserIds)) {
            userIds.addAll(extraUserIds);
        }
        invalidateUsers(userIds);
    }

    /**
     * 批量失效指定角色关联的所有用户权限缓存。
     */
    public void invalidateByRoleIds(Collection<Long> roleIds) {
        if (CollectionUtils.isEmpty(roleIds)) {
            return;
        }
        Set<Long> userIds = new HashSet<>();
        for (Long roleId : roleIds) {
            userIds.addAll(listUserIdsByRoleId(roleId));
        }
        invalidateUsers(userIds);
    }

    /**
     * 清空全部权限缓存。用于菜单/按钮本身变更（影响面广，难以精确定位用户）场景。
     */
    public void invalidateAll() {
        Set<String> keys = redisOperator.scan(CacheConstants.PERMISSION_USER_PREFIX + "*");
        if (!CollectionUtils.isEmpty(keys)) {
            for (String key : keys) {
                redisOperator.del(key);
            }
            log.info("已清空全部权限缓存, count={}", keys.size());
        }
    }

    /**
     * 批量失效指定用户的权限缓存。
     */
    public void invalidateUsers(Collection<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return;
        }
        for (Long userId : userIds) {
            redisOperator.del(CacheConstants.PERMISSION_USER_PREFIX + userId);
        }
        log.info("已失效权限缓存, userIds={}", userIds);
    }

    private Set<Long> listUserIdsByRoleId(Long roleId) {
        List<SysUserRoleDO> relations = userRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRoleDO>().eq(SysUserRoleDO::getRoleId, roleId));
        Set<Long> userIds = new HashSet<>(relations.size());
        for (SysUserRoleDO relation : relations) {
            userIds.add(relation.getUserId());
        }
        return userIds;
    }
}
