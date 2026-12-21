package com.vast.system.service;

import com.vast.system.dto.SysMenuDTO;
import com.vast.system.vo.SysMenuVO;

import java.util.List;

public interface SysMenuService {

    void save(SysMenuVO menuVO);

    void update(SysMenuVO menuVO);

    void remove(Long id);

    SysMenuDTO getById(Long id);

    /** 查询全部菜单并构建树形结构 */
    List<SysMenuDTO> listTree();

    /** 查询指定角色持有的菜单ID列表（含按钮） */
    List<Long> listMenuIdsByRoleId(Long roleId);
}
