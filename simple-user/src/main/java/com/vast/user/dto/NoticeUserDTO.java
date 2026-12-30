package com.vast.user.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 通知公告内部联系人信息（不脱敏，仅通过内部 Feign 调用传输）。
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
