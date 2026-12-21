package com.vast.system.dto;

import com.vast.common.base.dto.BaseDTO;
import lombok.Data;

/**
 * 角色信息。
 */
@Data
public class SysRoleDTO extends BaseDTO<Long> {

    private String roleName;
    private String roleCode;
    private Integer sortNo;
    private Integer status;
    private String remark;
}
