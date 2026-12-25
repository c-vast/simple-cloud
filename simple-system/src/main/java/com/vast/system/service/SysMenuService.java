package com.vast.system.service;

import com.vast.system.dto.SysMenuDTO;
import com.vast.system.vo.SysMenuVO;

import java.util.List;

/**
 * 菜单管理服务接口。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
public interface SysMenuService {

    /**
     * 新增菜单。
     *
     * @param menuVO 菜单信息
     */
    void save(SysMenuVO menuVO);

    /**
     * 更新菜单。
     *
     * @param menuVO 菜单信息
     */
    void update(SysMenuVO menuVO);

    /**
     * 删除菜单。
     *
     * @param id 菜单 ID
     */
    void remove(Long id);

    /**
     * 根据 ID 查询菜单。
     *
     * @param id 菜单 ID
     * @return 菜单信息
     */
    SysMenuDTO getById(Long id);

    /**
     * 查询全部菜单并构建树形结构。
     *
     * @return 菜单树
     */
    List<SysMenuDTO> listTree();

    /**
     * 查询指定角色持有的菜单ID列表（含按钮）。
     *
     * @param roleId 角色 ID
     * @return 菜单 ID 列表
     */
    List<Long> listMenuIdsByRoleId(Long roleId);
}
