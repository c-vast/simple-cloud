package com.vast.auth.dto;

import lombok.Data;

/**
 * 登录令牌结果。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Data
public class LoginResultDTO {
    private String accessToken;
    private String refreshToken;
}
