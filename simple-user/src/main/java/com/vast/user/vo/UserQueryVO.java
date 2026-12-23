package com.vast.user.vo;

import lombok.Data;

/**
 * 用户列表查询条件。
 */
@Data
public class UserQueryVO {
    private String username;
    private String nickname;
    private String mobile;
    private String email;
    private Integer enable;
    private Integer page = 1;
    private Integer size = 10;
}
