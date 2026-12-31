package com.vast.notice.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户服务内部提供的联系人信息（不脱敏，仅用于内部推送）。
 */
@Data
public class NoticeUserDTO implements Serializable {

    private Long id;
    private String username;
    private String nickname;
    private String email;
    private String mobile;
    private Long deptId;
    private Integer enable;
}
