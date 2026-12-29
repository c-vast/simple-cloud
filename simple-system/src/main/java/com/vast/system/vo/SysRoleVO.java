package com.vast.system.vo;

import com.vast.common.annotation.valid.InsertValid;
import com.vast.common.annotation.valid.UpdateValid;
import com.vast.common.base.vo.BaseVO;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 角色请求对象。
 */
@Data
public class SysRoleVO extends BaseVO<Long> {

    @NotBlank(message = "{validation.role.name.not.blank}", groups = {InsertValid.class, UpdateValid.class})
    private String roleName;

    @NotBlank(message = "{validation.role.code.not.blank}", groups = {InsertValid.class, UpdateValid.class})
    private String roleCode;

    private Integer sortNo;
    private Integer status;
    private String remark;
}
