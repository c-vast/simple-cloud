package com.vast.auth.service;

import com.vast.auth.dto.LoginResultDTO;

/**
 * 鉴权服务接口。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
public interface AuthService {

    /**
     * 用户登录并签发令牌。
     *
     * @param username 用户名
     * @param password 密码
     * @return 登录令牌结果
     */
    LoginResultDTO login(String username, String password);

    /**
     * 刷新令牌。
     *
     * @param refreshToken 刷新令牌
     * @return 新的登录令牌结果
     */
    LoginResultDTO refreshToken(String refreshToken);
}
