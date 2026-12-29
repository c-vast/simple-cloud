package com.vast.system.vo;

import com.vast.common.annotation.valid.InsertValid;
import com.vast.common.annotation.valid.UpdateValid;
import com.vast.common.base.vo.BaseVO;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 部门请求对象。
 */
@Data
public class SysDeptVO extends BaseVO<Long> {

    private Long parentId;

    @NotBlank(message = "{validation.dept.name.not.blank}", groups = {InsertValid.class, UpdateValid.class})
    private String deptName;

    private Integer sortNo;
    private String leader;
    private String phone;
    private Integer status;
}
