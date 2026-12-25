package com.vast.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vast.system.dto.SysMenuDTO;
import com.vast.system.dto.UserPermissionDTO;
import com.vast.system.entity.SysMenuDO;
import com.vast.system.entity.SysRoleDO;
import com.vast.system.entity.SysRoleMenuDO;
import com.vast.system.entity.SysUserRoleDO;
import com.vast.system.mapper.SysMenuMapper;
import com.vast.system.mapper.SysRoleMapper;
import com.vast.system.mapper.SysRoleMenuMapper;
import com.vast.system.mapper.SysUserRoleMapper;
import com.vast.system.service.SysPermissionService;
import com.vast.system.util.MenuTreeUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SysPermissionServiceImpl implements SysPermissionService {

    private static final int STATUS_NORMAL = 1;

    @Autowired
    private SysUserRoleMapper userRoleMapper;
    @Autowired
    private SysRoleMapper roleMapper;
    @Autowired
    private SysRoleMenuMapper roleMenuMapper;
    @Autowired
    private SysMenuMapper menuMapper;

    @Override
    public UserPermissionDTO getUserPermissions(Long userId) {
        UserPermissionDTO result = new UserPermissionDTO();
        result.setUserId(userId);
        result.setRoleCodes(Collections.emptyList());
        result.setPermissions(Collections.emptyList());
        result.setMenus(Collections.emptyList());

        // 1. 查询用户持有的角色ID
        List<SysUserRoleDO> userRoles = userRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRoleDO>().eq(SysUserRoleDO::getUserId, userId));
        if (CollectionUtils.isEmpty(userRoles)) {
            return result;
        }
        List<Long> roleIds = userRoles.stream().map(SysUserRoleDO::getRoleId).collect(Collectors.toList());

        // 2. 查询正常状态的角色编码
        List<SysRoleDO> roles = roleMapper.selectList(
                new LambdaQueryWrapper<SysRoleDO>()
                        .in(SysRoleDO::getId, roleIds)
                        .eq(SysRoleDO::getStatus, STATUS_NORMAL));
        List<String> roleCodes = roles.stream()
                .map(SysRoleDO::getRoleCode)
                .filter(StringUtils::hasText)
                .collect(Collectors.toList());
        result.setRoleCodes(roleCodes);

        // 3. 查询这些角色持有的菜单ID（去重）
        List<SysRoleMenuDO> roleMenus = roleMenuMapper.selectList(
                new LambdaQueryWrapper<SysRoleMenuDO>().in(SysRoleMenuDO::getRoleId, roleIds));
        if (CollectionUtils.isEmpty(roleMenus)) {
            return result;
        }
        Set<Long> menuIds = roleMenus.stream().map(SysRoleMenuDO::getMenuId).collect(Collectors.toSet());

        // 4. 查询正常状态的菜单（含按钮）
        List<SysMenuDO> menuDOList = menuMapper.selectList(
                new LambdaQueryWrapper<SysMenuDO>()
                        .in(SysMenuDO::getId, menuIds)
                        .eq(SysMenuDO::getStatus, STATUS_NORMAL)
                        .orderByAsc(SysMenuDO::getSortNo));
        List<SysMenuDTO> menus = menuDOList.stream().map(this::convert).collect(Collectors.toList());

        // 5. 收集权限标识（去重）
        List<String> permissions = menus.stream()
                .map(SysMenuDTO::getPermission)
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());
        result.setPermissions(permissions);

        // 6. 构建菜单树
        result.setMenus(MenuTreeUtils.buildTree(menus));
        return result;
    }

    private SysMenuDTO convert(SysMenuDO menuDO) {
        SysMenuDTO dto = new SysMenuDTO();
        BeanUtils.copyProperties(menuDO, dto);
        return dto;
    }
}
