package com.vast.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vast.user.dto.UserDTO;
import com.vast.user.entity.UserDO;
import com.vast.user.vo.UserExcel;
import com.vast.user.vo.UserVO;

import java.util.List;

public interface UserService {

    void register(UserVO userVO);

    UserDTO getUserByUsername(String username);

    Page<UserDO> getPageUsers(Integer page, Integer size);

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
}
