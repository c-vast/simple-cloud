package com.vast.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vast.common.web.exception.BusinessException;
import com.vast.common.web.util.I18nUtils;
import com.vast.system.component.PermissionCacheInvalidator;
import com.vast.system.converter.SysMenuConverter;
import com.vast.system.dto.SysMenuDTO;
import com.vast.system.entity.SysMenuDO;
import com.vast.system.entity.SysRoleMenuDO;
import com.vast.system.mapper.SysMenuMapper;
import com.vast.system.mapper.SysRoleMenuMapper;
import com.vast.system.service.SysMenuService;
import com.vast.system.util.MenuTreeUtils;
import com.vast.system.vo.SysMenuVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SysMenuServiceImpl implements SysMenuService {

    private static final int STATUS_NORMAL = 1;
    private static final int INSERT_SUCCESS = 1;

    @Autowired
    private SysMenuMapper menuMapper;
    @Autowired
    private SysRoleMenuMapper roleMenuMapper;
    @Autowired
    private PermissionCacheInvalidator cacheInvalidator;
    @Autowired
    private SysMenuConverter menuConverter;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(SysMenuVO menuVO) {
        SysMenuDO menuDO = menuConverter.toDO(menuVO);
        if (menuDO.getStatus() == null) {
            menuDO.setStatus(STATUS_NORMAL);
        }
        if (menuMapper.insert(menuDO) != INSERT_SUCCESS) {
            throw new BusinessException(I18nUtils.msg("system.menu.insert.failed"));
        }
        cacheInvalidator.invalidateAll();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(SysMenuVO menuVO) {
        if (menuVO.getId() == null) {
            throw new BusinessException(I18nUtils.msg("system.menu.id.blank"));
        }
        if (menuVO.getParentId() != null && menuVO.getParentId().equals(menuVO.getId())) {
            throw new BusinessException(I18nUtils.msg("system.menu.parent.self"));
        }
        SysMenuDO menuDO = menuConverter.toDO(menuVO);
        if (menuMapper.updateById(menuDO) != INSERT_SUCCESS) {
            throw new BusinessException(I18nUtils.msg("system.menu.update.failed"));
        }
        cacheInvalidator.invalidateAll();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(Long id) {
        long childCount = menuMapper.selectCount(
                new LambdaQueryWrapper<SysMenuDO>().eq(SysMenuDO::getParentId, id));
        if (childCount > 0) {
            throw new BusinessException(I18nUtils.msg("system.menu.has.children"));
        }
        menuMapper.deleteById(id);
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenuDO>().eq(SysRoleMenuDO::getMenuId, id));
        cacheInvalidator.invalidateAll();
    }

    @Override
    public SysMenuDTO getById(Long id) {
        SysMenuDO menuDO = menuMapper.selectById(id);
        return menuConverter.toDTO(menuDO);
    }

    @Override
    public List<SysMenuDTO> listTree() {
        List<SysMenuDO> menuDOList = menuMapper.selectList(
                new LambdaQueryWrapper<SysMenuDO>().orderByAsc(SysMenuDO::getSortNo));
        List<SysMenuDTO> all = menuDOList.stream().map(menuConverter::toDTO).collect(Collectors.toList());
        return MenuTreeUtils.buildTree(all);
    }

    @Override
    public List<Long> listMenuIdsByRoleId(Long roleId) {
        List<SysRoleMenuDO> relations = roleMenuMapper.selectList(
                new LambdaQueryWrapper<SysRoleMenuDO>().eq(SysRoleMenuDO::getRoleId, roleId));
        return relations.stream().map(SysRoleMenuDO::getMenuId).collect(Collectors.toList());
    }
}
