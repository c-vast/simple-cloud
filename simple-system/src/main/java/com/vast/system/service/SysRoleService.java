package com.vast.system.service;

import com.vast.system.dto.SysRoleDTO;
import com.vast.system.dto.UserDTO;
import com.vast.system.vo.DeptRoleAssignVO;
import com.vast.system.vo.RoleAssignVO;
import com.vast.system.vo.SysRoleVO;
import com.vast.system.vo.UserRoleAssignVO;

import java.util.List;

/**
 * 角色管理服务接口。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
public interface SysRoleService {

    /**
     * 新增角色。
     *
     * @param roleVO 角色信息
     */
    void save(SysRoleVO roleVO);

    /**
     * 更新角色。
     *
     * @param roleVO 角色信息
     */
    void update(SysRoleVO roleVO);

    /**
     * 删除角色。
     *
     * @param id 角色 ID
     */
    void remove(Long id);

    /**
     * 根据 ID 查询角色。
     *
     * @param id 角色 ID
     * @return 角色信息
     */
    SysRoleDTO getById(Long id);

    /**
     * 查询全部角色。
     *
     * @return 角色列表
     */
    List<SysRoleDTO> listAll();

    /**
     * 查询指定用户已分配的角色。
     *
     * @param userId 用户 ID
     * @return 角色列表
     */
    List<SysRoleDTO> listRolesByUserId(Long userId);

    /**
     * 查询指定角色已分配的用户。
     *
     * @param roleId 角色 ID
     * @return 用户列表
     */
    List<UserDTO> listUsersByRoleId(Long roleId);

    /**
     * 按多个角色ID查询关联的用户ID列表（供通知公告服务解析角色发布范围）。
     */
    List<Long> listUserIdsByRoleIds(List<Long> roleIds);

    /**
     * 给用户分配角色（先删后插）。
     *
     * @param assignVO 角色分配信息
     */
    void assignUsers(RoleAssignVO assignVO);

    /**
     * 按用户追加角色关联（内部服务调用，不清除用户已有角色）。
     *
     * @param assignVO 角色分配信息
     */
    void assignRolesToUser(UserRoleAssignVO assignVO);

    /**
     * 给角色分配菜单/按钮（先删后插）。
     *
     * @param assignVO 菜单分配信息
     */
    void assignMenus(RoleAssignVO assignVO);

    /**
     * 查询角色已分配的菜单ID列表。
     *
     * @param roleId 角色 ID
     * @return 菜单 ID 列表
     */
    List<Long> listMenuIdsByRoleId(Long roleId);

    /**
     * 给角色分配数据权限部门（先删后插）。
     *
     * @param assignVO 部门分配信息
     */
    void assignDepts(RoleAssignVO assignVO);

    /**
     * 查询角色已分配的部门ID列表。
     *
     * @param roleId 角色 ID
     * @return 部门 ID 列表
     */
    List<Long> listDeptIdsByRoleId(Long roleId);

    /**
     * 按角色追加部门数据权限关联（内部服务调用，不清除角色已有部门）。
     *
     * @param assignVO 角色与部门关联信息
     */
    void assignDeptsToRole(DeptRoleAssignVO assignVO);
}
