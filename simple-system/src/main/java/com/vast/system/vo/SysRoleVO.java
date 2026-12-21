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

    @NotBlank(message = "角色名称不能为空", groups = {InsertValid.class, UpdateValid.class})
    private String roleName;

    @NotBlank(message = "角色编码不能为空", groups = {InsertValid.class, UpdateValid.class})
    private String roleCode;

    private Integer sortNo;
    private Integer status;
    private String remark;
}
