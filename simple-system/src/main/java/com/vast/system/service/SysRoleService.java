package com.vast.system.service;

import com.vast.system.dto.SysRoleDTO;
import com.vast.system.dto.UserDTO;
import com.vast.system.vo.RoleAssignVO;
import com.vast.system.vo.SysRoleVO;
import com.vast.system.vo.UserRoleAssignVO;

import java.util.List;

public interface SysRoleService {

    void save(SysRoleVO roleVO);

    void update(SysRoleVO roleVO);

    void remove(Long id);

    SysRoleDTO getById(Long id);

    List<SysRoleDTO> listAll();

    /** 查询指定用户已分配的角色 */
    List<SysRoleDTO> listRolesByUserId(Long userId);

    /** 查询指定角色已分配的用户 */
    List<UserDTO> listUsersByRoleId(Long roleId);

    /** 给用户分配角色（先删后插） */
    void assignUsers(RoleAssignVO assignVO);

    /** 按用户追加角色关联（内部服务调用，不清除用户已有角色） */
    void assignRolesToUser(UserRoleAssignVO assignVO);

    /** 给角色分配菜单/按钮（先删后插） */
    void assignMenus(RoleAssignVO assignVO);

    /** 查询角色已分配的菜单ID列表 */
    List<Long> listMenuIdsByRoleId(Long roleId);

    /** 给角色分配数据权限部门（先删后插） */
    void assignDepts(RoleAssignVO assignVO);

    /** 查询角色已分配的部门ID列表 */
    List<Long> listDeptIdsByRoleId(Long roleId);
}
