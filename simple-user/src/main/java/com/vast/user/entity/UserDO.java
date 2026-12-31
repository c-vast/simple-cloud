package com.vast.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.vast.common.base.entity.BaseLogicDO;
import lombok.Data;

@Data
@TableName("t_user")
public class UserDO extends BaseLogicDO<Long,UserDO> {
    private String username;
    private String password;
    private String nickname;
    private String email;
    private String mobile;
    private Integer enable;
    /** 所属部门ID */
    private Long deptId;
    /** 头像文件ID（关联 simple_file.t_file_info.id） */
    private Long avatarFileId;
}
