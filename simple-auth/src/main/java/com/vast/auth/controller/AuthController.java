package com.vast.auth.controller;

import com.vast.auth.dto.LoginResultDTO;
import com.vast.auth.service.AuthService;
import com.vast.common.web.annotation.OperationLog;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 鉴权接口控制器。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Tag(name = "鉴权管理")
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * 用户登录并签发访问令牌与刷新令牌。
     *
     * @param username 用户名
     * @param password 密码
     * @return 登录令牌结果
     */
    @Operation(summary = "登录")
    @OperationLog(module = "鉴权管理", action = "登录", sensitiveArgs = {1})
    @PostMapping("/login")
    public LoginResultDTO login(@RequestParam String username, @RequestParam String password) {
        return authService.login(username, password);
    }

    /**
     * 使用刷新令牌换取新的访问令牌与刷新令牌。
     *
     * @param refreshToken 刷新令牌
     * @return 登录令牌结果
     */
    @Operation(summary = "刷新token")
    @PostMapping("/refreshToken")
    public LoginResultDTO refreshToken(@RequestParam String refreshToken) {
        return authService.refreshToken(refreshToken);
    }
}
