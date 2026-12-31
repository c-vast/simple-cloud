package com.vast.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vast.common.web.audit.OperationLogQueryVO;
import com.vast.common.web.audit.OperationLogRecord;
import com.vast.user.dto.NoticeUserDTO;
import com.vast.user.dto.UserDTO;
import com.vast.user.dto.UserDetailDTO;
import com.vast.user.entity.UserDO;
import com.vast.user.vo.ChangePasswordVO;
import com.vast.user.vo.ResetPasswordVO;
import com.vast.user.vo.UserAddVO;
import com.vast.user.vo.UserExcelVO;
import com.vast.user.vo.UserQueryVO;
import com.vast.user.vo.UserUpdateVO;
import com.vast.user.vo.UserVO;

import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 用户管理服务接口。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
public interface UserService {

    /**
     * 注册用户。
     *
     * @param userVO 用户信息
     */
    void register(UserVO userVO);

    /**
     * 后台添加用户（同步建立用户-部门、用户-角色及角色-部门关联）。
     */
    void addUser(UserAddVO userAddVO);

    /**
     * 根据用户名查询用户信息（含密码密文，供内部认证使用）。
     *
     * @param username 用户名
     * @return 用户信息
     */
    UserDTO getUserByUsername(String username);

    /**
     * 分页查询所有用户（密码脱敏）。
     *
     * @param page 页码
     * @param size 每页条数
     * @return 用户分页结果
     */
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
    void importOne(UserExcelVO userExcel);

    /**
     * 按与用户列表一致的条件导出用户数据（不分页，密码脱敏）。
     */
    List<UserExcelVO> exportUsers(UserQueryVO queryVO);

    /**
     * 清理指定部门的用户归属关联（供部门删除时内部调用）。
     */
    void clearDeptId(Long deptId);

    /**
     * 根据用户ID查询用户（供其他服务通过 Feign 调用）。
     */
    UserDTO getUserDTOById(Long id);

    /**
     * 根据用户ID列表批量查询用户（供其他服务通过 Feign 调用）。
     */
    List<UserDTO> listUsersByIds(List<Long> ids);

    /**
     * 查询全部启用用户的联系人信息（供通知公告推送内部调用，不脱敏）。
     */
    List<NoticeUserDTO> listNoticeUsers();

    /**
     * 按条件分页查询操作审计日志（转发至 simple-system 统一查询）。
     */
    Page<OperationLogRecord> listOperationLogs(OperationLogQueryVO queryVO);

    /**
     * 上传当前登录用户的头像（经 simple-file 内部接口保存图片，并清理旧头像）。
     */
    UserDetailDTO uploadAvatar(MultipartFile file);

    /**
     * 读取指定用户的头像文件内容。
     */
    ResponseEntity<byte[]> getAvatar(Long userId);

    /**
     * 删除当前登录用户的头像（清空关联并删除文件服务中的图片）。
     */
    void deleteAvatar();
}
