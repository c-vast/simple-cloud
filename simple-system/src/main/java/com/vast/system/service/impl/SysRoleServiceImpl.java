package com.vast.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vast.common.web.exception.BusinessException;
import com.vast.common.web.result.Result;
import com.vast.system.component.PermissionCacheInvalidator;
import com.vast.system.converter.SysRoleConverter;
import com.vast.system.dto.SysRoleDTO;
import com.vast.system.dto.UserDTO;
import com.vast.system.entity.SysDeptDO;
import com.vast.system.entity.SysRoleDO;
import com.vast.system.entity.SysRoleDeptDO;
import com.vast.system.entity.SysRoleMenuDO;
import com.vast.system.entity.SysUserRoleDO;
import com.vast.system.feign.UserFeignClient;
import com.vast.system.mapper.SysDeptMapper;
import com.vast.system.mapper.SysRoleDeptMapper;
import com.vast.system.mapper.SysRoleMapper;
import com.vast.system.mapper.SysRoleMenuMapper;
import com.vast.system.mapper.SysUserRoleMapper;
import com.vast.system.service.SysRoleService;
import com.vast.system.vo.DeptRoleAssignVO;
import com.vast.system.vo.RoleAssignVO;
import com.vast.system.vo.SysRoleVO;
import com.vast.system.vo.UserRoleAssignVO;
import com.vast.common.web.util.I18nUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SysRoleServiceImpl implements SysRoleService {

    private static final int STATUS_NORMAL = 1;
    private static final int INSERT_SUCCESS = 1;

    @Autowired
    private SysRoleMapper roleMapper;
    @Autowired
    private SysUserRoleMapper userRoleMapper;
    @Autowired
    private SysRoleMenuMapper roleMenuMapper;
    @Autowired
    private SysRoleDeptMapper roleDeptMapper;
    @Autowired
    private SysDeptMapper deptMapper;
    @Autowired
    private UserFeignClient userFeignClient;
    @Autowired
    private PermissionCacheInvalidator cacheInvalidator;
    @Autowired
    private SysRoleConverter roleConverter;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(SysRoleVO roleVO) {
        checkCodeUnique(roleVO.getRoleCode(), null);
        SysRoleDO roleDO = roleConverter.toDO(roleVO);
        if (roleDO.getStatus() == null) {
            roleDO.setStatus(STATUS_NORMAL);
        }
        if (roleMapper.insert(roleDO) != INSERT_SUCCESS) {
            throw new BusinessException(I18nUtils.msg("system.role.insert.failed"));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(SysRoleVO roleVO) {
        if (roleVO.getId() == null) {
            throw new BusinessException(I18nUtils.msg("system.role.id.blank"));
        }
        checkCodeUnique(roleVO.getRoleCode(), roleVO.getId());
        SysRoleDO roleDO = roleConverter.toDO(roleVO);
        if (roleMapper.updateById(roleDO) != INSERT_SUCCESS) {
            throw new BusinessException(I18nUtils.msg("system.role.update.failed"));
        }
        cacheInvalidator.invalidateByRoleId(roleVO.getId(), null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(Long id) {
        // 删除关联前先失效缓存，删除后无法再查出持有用户
        cacheInvalidator.invalidateByRoleId(id, null);
        roleMapper.deleteById(id);
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRoleDO>().eq(SysUserRoleDO::getRoleId, id));
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenuDO>().eq(SysRoleMenuDO::getRoleId, id));
        roleDeptMapper.delete(new LambdaQueryWrapper<SysRoleDeptDO>().eq(SysRoleDeptDO::getRoleId, id));
    }

    @Override
    public SysRoleDTO getById(Long id) {
        SysRoleDO roleDO = roleMapper.selectById(id);
        return convert(roleDO);
    }

    @Override
    public List<SysRoleDTO> listAll() {
        List<SysRoleDO> roleDOList = roleMapper.selectList(
                new LambdaQueryWrapper<SysRoleDO>().orderByAsc(SysRoleDO::getSortNo));
        return roleDOList.stream().map(this::convert).collect(Collectors.toList());
    }

    @Override
    public List<SysRoleDTO> listRolesByUserId(Long userId) {
        List<SysUserRoleDO> relations = userRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRoleDO>().eq(SysUserRoleDO::getUserId, userId));
        if (CollectionUtils.isEmpty(relations)) {
            return new ArrayList<>();
        }
        List<Long> roleIds = relations.stream().map(SysUserRoleDO::getRoleId).collect(Collectors.toList());
        List<SysRoleDO> roleDOList = roleMapper.selectBatchIds(roleIds);
        return roleDOList.stream().map(this::convert).collect(Collectors.toList());
    }

    @Override
    public List<UserDTO> listUsersByRoleId(Long roleId) {
        List<SysUserRoleDO> relations = userRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRoleDO>().eq(SysUserRoleDO::getRoleId, roleId));
        if (CollectionUtils.isEmpty(relations)) {
            return new ArrayList<>();
        }
        List<Long> userIds = relations.stream().map(SysUserRoleDO::getUserId).collect(Collectors.toList());
        Result<List<UserDTO>> result = userFeignClient.listUsersByIds(userIds);
        if (result == null || !Boolean.TRUE.equals(result.getSuccess())) {
            String detail = result == null || result.getMessage() == null
                    ? "" : I18nUtils.msg("common.message.separator") + result.getMessage();
            throw new BusinessException(I18nUtils.msg("system.role.users.query.failed") + detail);
        }
        return result.getData() == null ? new ArrayList<>() : result.getData();
    }

    @Override
    public List<Long> listUserIdsByRoleIds(List<Long> roleIds) {
        if (CollectionUtils.isEmpty(roleIds)) {
            return new ArrayList<>();
        }
        List<SysUserRoleDO> relations = userRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRoleDO>().in(SysUserRoleDO::getRoleId, roleIds));
        return relations.stream().map(SysUserRoleDO::getUserId).distinct().collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignUsers(RoleAssignVO assignVO) {
        Long roleId = assignVO.getRoleId();
        // 删除前失效旧用户缓存，插入后失效新用户缓存
        cacheInvalidator.invalidateByRoleId(roleId, null);
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRoleDO>().eq(SysUserRoleDO::getRoleId, roleId));
        insertUserRoles(roleId, assignVO.getUserIds());
        cacheInvalidator.invalidateByRoleId(roleId, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRolesToUser(UserRoleAssignVO assignVO) {
        Long userId = assignVO.getUserId();
        if (userId == null) {
            throw new BusinessException(I18nUtils.msg("validation.user.id.not.null"));
        }
        List<Long> roleIds = assignVO.getRoleIds();
        if (CollectionUtils.isEmpty(roleIds)) {
            return;
        }
        List<Long> distinctRoleIds = normalizeIds(roleIds);
        if (distinctRoleIds.isEmpty()) {
            return;
        }
        // 校验角色存在，避免写入无效关联
        assertRoleExists(distinctRoleIds);
        Set<Long> existingRoleIds = userRoleMapper.selectList(
                        new LambdaQueryWrapper<SysUserRoleDO>().eq(SysUserRoleDO::getUserId, userId))
                .stream()
                .map(SysUserRoleDO::getRoleId)
                .collect(Collectors.toSet());
        for (Long roleId : distinctRoleIds) {
            if (!existingRoleIds.contains(roleId)) {
                SysUserRoleDO relation = new SysUserRoleDO();
                relation.setUserId(userId);
                relation.setRoleId(roleId);
                userRoleMapper.insert(relation);
            }
        }
        // 用户新增角色后，清除该用户的网关权限缓存
        cacheInvalidator.invalidateUsers(Collections.singleton(userId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignMenus(RoleAssignVO assignVO) {
        Long roleId = assignVO.getRoleId();
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenuDO>().eq(SysRoleMenuDO::getRoleId, roleId));
        insertRoleMenus(roleId, assignVO.getMenuIds());
        cacheInvalidator.invalidateByRoleId(roleId, null);
    }

    @Override
    public List<Long> listMenuIdsByRoleId(Long roleId) {
        List<SysRoleMenuDO> relations = roleMenuMapper.selectList(
                new LambdaQueryWrapper<SysRoleMenuDO>().eq(SysRoleMenuDO::getRoleId, roleId));
        return relations.stream().map(SysRoleMenuDO::getMenuId).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignDepts(RoleAssignVO assignVO) {
        Long roleId = assignVO.getRoleId();
        if (roleId == null) {
            throw new BusinessException(I18nUtils.msg("system.role.id.blank"));
        }
        assertRoleExists(Collections.singletonList(roleId));
        List<Long> distinctDeptIds = normalizeIds(assignVO.getDeptIds());
        assertDeptExists(distinctDeptIds);
        roleDeptMapper.delete(new LambdaQueryWrapper<SysRoleDeptDO>().eq(SysRoleDeptDO::getRoleId, roleId));
        insertRoleDepts(roleId, distinctDeptIds);
        cacheInvalidator.invalidateByRoleId(roleId, null);
    }

    @Override
    public List<Long> listDeptIdsByRoleId(Long roleId) {
        List<SysRoleDeptDO> relations = roleDeptMapper.selectList(
                new LambdaQueryWrapper<SysRoleDeptDO>().eq(SysRoleDeptDO::getRoleId, roleId));
        return relations.stream().map(SysRoleDeptDO::getDeptId).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignDeptsToRole(DeptRoleAssignVO assignVO) {
        List<Long> distinctRoleIds = normalizeIds(assignVO.getRoleIds());
        Long deptId = assignVO.getDeptId();
        if (distinctRoleIds.isEmpty() || deptId == null) {
            return;
        }
        assertRoleExists(distinctRoleIds);
        assertDeptExists(Collections.singletonList(deptId));
        for (Long roleId : distinctRoleIds) {
            long count = roleDeptMapper.selectCount(
                    new LambdaQueryWrapper<SysRoleDeptDO>()
                            .eq(SysRoleDeptDO::getRoleId, roleId)
                            .eq(SysRoleDeptDO::getDeptId, deptId));
            if (count == 0) {
                SysRoleDeptDO relation = new SysRoleDeptDO();
                relation.setRoleId(roleId);
                relation.setDeptId(deptId);
                roleDeptMapper.insert(relation);
            }
        }
        cacheInvalidator.invalidateByRoleIds(distinctRoleIds);
    }

    private void checkCodeUnique(String roleCode, Long excludeId) {
        LambdaQueryWrapper<SysRoleDO> wrapper = new LambdaQueryWrapper<SysRoleDO>()
                .eq(SysRoleDO::getRoleCode, roleCode)
                .ne(excludeId != null, SysRoleDO::getId, excludeId);
        if (roleMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(I18nUtils.msg("system.role.code.duplicate"));
        }
    }

    private List<Long> normalizeIds(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return Collections.emptyList();
        }
        return ids.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
    }

    private void assertRoleExists(List<Long> roleIds) {
        if (CollectionUtils.isEmpty(roleIds)) {
            return;
        }
        if (roleMapper.selectBatchIds(roleIds).size() != roleIds.size()) {
            throw new BusinessException(I18nUtils.msg("system.role.not.exists"));
        }
    }

    private void assertDeptExists(List<Long> deptIds) {
        if (CollectionUtils.isEmpty(deptIds)) {
            return;
        }
        if (deptMapper.selectBatchIds(deptIds).size() != deptIds.size()) {
            throw new BusinessException(I18nUtils.msg("system.dept.not.exists"));
        }
    }

    private void insertUserRoles(Long roleId, List<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return;
        }
        for (Long userId : userIds) {
            SysUserRoleDO relation = new SysUserRoleDO();
            relation.setRoleId(roleId);
            relation.setUserId(userId);
            userRoleMapper.insert(relation);
        }
    }

    private void insertRoleMenus(Long roleId, List<Long> menuIds) {
        if (CollectionUtils.isEmpty(menuIds)) {
            return;
        }
        for (Long menuId : menuIds) {
            SysRoleMenuDO relation = new SysRoleMenuDO();
            relation.setRoleId(roleId);
            relation.setMenuId(menuId);
            roleMenuMapper.insert(relation);
        }
    }

    private void insertRoleDepts(Long roleId, List<Long> deptIds) {
        if (CollectionUtils.isEmpty(deptIds)) {
            return;
        }
        for (Long deptId : deptIds) {
            SysRoleDeptDO relation = new SysRoleDeptDO();
            relation.setRoleId(roleId);
            relation.setDeptId(deptId);
            roleDeptMapper.insert(relation);
        }
    }

    private SysRoleDTO convert(SysRoleDO roleDO) {
        return roleConverter.toDTO(roleDO);
    }
}
