package com.vast.user.dto;

import com.vast.common.base.dto.BaseDTO;
import lombok.Data;

import java.util.Date;

/**
 * 用户详情/列表展示 DTO，不含密码。
 */
@Data
public class UserDetailDTO extends BaseDTO<Long> {
    private String username;
    private String nickname;
    private String email;
    private String mobile;
    private Integer enable;
    private Long deptId;
    private Long avatarFileId;
    /** 头像访问路径：/api/users/user/avatar/{userId}?fileId={avatarFileId} */
    private String avatarUrl;
    private Date createTime;
    private Date updateTime;
}
