package com.vast.auth.service.impl;

import com.vast.auth.dto.LoginResultDTO;
import com.vast.auth.dto.UserDTO;
import com.vast.auth.feign.UserFeignClient;
import com.vast.auth.service.AuthService;
import com.vast.common.component.JwtComponent;
import com.vast.common.util.PasswordUtils;
import com.vast.common.web.enums.ResultCode;
import com.vast.common.web.exception.BusinessException;
import com.vast.common.web.result.Result;
import com.vast.common.web.util.I18nUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 鉴权服务实现。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    private static final String CLAIM_USER_ID = "userId";
    private static final int MAX_CREDENTIAL_LENGTH = 128;

    @Autowired
    private UserFeignClient userFeignClient;

    @Autowired
    private JwtComponent jwtComponent;

    @Override
    public LoginResultDTO login(String username, String password) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)
                || username.length() > MAX_CREDENTIAL_LENGTH || password.length() > MAX_CREDENTIAL_LENGTH) {
            throw new BusinessException(I18nUtils.msg("auth.login.credential.invalid"));
        }
        Result<UserDTO> result = userFeignClient.getUser(username);
        if (!Boolean.TRUE.equals(result.getSuccess())) {
            throw new BusinessException(result.getCode(), result.getMessage());
        }
        UserDTO userDTO = result.getData();
        if (userDTO == null || !PasswordUtils.matches(password, userDTO.getPassword())) {
            throw new BusinessException(I18nUtils.msg("auth.login.failed"));
        }

        String token = jwtComponent.createAccessToken(userDTO.getId(), userDTO.getUsername());
        String refreshToken = jwtComponent.createRefreshToken(userDTO.getId(), userDTO.getUsername());

        LoginResultDTO loginResultDTO = new LoginResultDTO();
        loginResultDTO.setAccessToken(token);
        loginResultDTO.setRefreshToken(refreshToken);
        log.info("login success, username: {}", username);
        return loginResultDTO;
    }

    @Override
    public LoginResultDTO refreshToken(String refreshToken) {
        if (!StringUtils.hasText(refreshToken)) {
            throw new BusinessException(I18nUtils.msg("auth.refresh.token.blank"));
        }
        Claims claims;
        try {
            claims = jwtComponent.parseRefreshToken(refreshToken);
        } catch (JwtException e) {
            log.warn("解析刷新令牌失败", e);
            throw new BusinessException(ResultCode.FAILURE.getCode(), I18nUtils.msg("auth.refresh.token.invalid"), e);
        }
        String username = claims.getSubject();
        Long userId = claims.get(CLAIM_USER_ID, Long.class);

        String newAccessToken = jwtComponent.createAccessToken(userId, username);
        String newRefreshToken = jwtComponent.createRefreshToken(userId, username);

        LoginResultDTO loginResultDTO = new LoginResultDTO();
        loginResultDTO.setAccessToken(newAccessToken);
        loginResultDTO.setRefreshToken(newRefreshToken);
        log.info("refresh token success, username: {}", username);
        return loginResultDTO;
    }
}
