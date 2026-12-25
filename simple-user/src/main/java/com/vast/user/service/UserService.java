package com.vast.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vast.common.web.audit.OperationLogQueryVO;
import com.vast.common.web.audit.OperationLogRecord;
import com.vast.user.dto.UserDTO;
import com.vast.user.dto.UserDetailDTO;
import com.vast.user.entity.UserDO;
import com.vast.user.vo.ChangePasswordVO;
import com.vast.user.vo.ResetPasswordVO;
import com.vast.user.vo.UserAddVO;
import com.vast.user.vo.UserExcel;
import com.vast.user.vo.UserQueryVO;
import com.vast.user.vo.UserUpdateVO;
import com.vast.user.vo.UserVO;

import java.util.List;

public interface UserService {

    void register(UserVO userVO);

    /**
     * 后台添加用户（仿照注册流程，并同步建立用户-角色关联）。
     */
    void addUser(UserAddVO userAddVO);

    UserDTO getUserByUsername(String username);

    Page<UserDO> getPageUsers(Integer page, Integer size);

    /**
     * 按条件分页查询用户列表（脱敏，不含密码）。
     */
    Page<UserDetailDTO> listUsers(UserQueryVO queryVO);

    /**
     * 查询用户详情（脱敏，不含密码）。
     */
    UserDetailDTO getUserDetail(Long id);

    /**
     * 修改当前登录用户的密码（需校验旧密码）。
     */
    void changePassword(ChangePasswordVO changePasswordVO);

    /**
     * 管理员重置指定用户密码（无需旧密码）。
     */
    void resetPassword(ResetPasswordVO resetPasswordVO);

    /**
     * 修改用户信息。
     */
    void updateUser(UserUpdateVO userUpdateVO);

    /**
     * 删除用户（逻辑删除）。
     */
    void remove(Long id);

    /**
     * 批量删除用户（逻辑删除）。
     */
    void batchRemove(List<Long> ids);

    /**
     * 启用/禁用用户。
     */
    void updateEnable(Long id, Integer enable);

    /**
     * 批量启用/禁用用户。
     */
    void batchUpdateEnable(List<Long> ids, Integer enable);

    /**
     * 导入单个用户（Excel 解析回调使用）。
     */
    void importOne(UserExcel userExcel);

    /**
     * 导出全部用户数据。
     */
    List<UserExcel> exportUsers();

    /**
     * 根据用户ID查询用户（供其他服务通过 Feign 调用）。
     */
    UserDTO getUserDTOById(Long id);

    /**
     * 根据用户ID列表批量查询用户（供其他服务通过 Feign 调用）。
     */
    List<UserDTO> listUsersByIds(List<Long> ids);

    /**
     * 按条件分页查询操作审计日志（转发至 simple-system 统一查询）。
     */
    Page<OperationLogRecord> listOperationLogs(OperationLogQueryVO queryVO);
}
