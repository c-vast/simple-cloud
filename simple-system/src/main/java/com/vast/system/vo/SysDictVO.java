package com.vast.system.vo;

import com.vast.common.annotation.valid.InsertValid;
import com.vast.common.annotation.valid.UpdateValid;
import com.vast.common.base.vo.BaseVO;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class SysDictVO extends BaseVO<Long> {

    @NotBlank(message = "字典类型不能为空", groups = {InsertValid.class, UpdateValid.class})
    private String dictType;

    @NotBlank(message = "字典编码不能为空", groups = {InsertValid.class, UpdateValid.class})
    private String dictCode;

    @NotBlank(message = "字典名称不能为空", groups = {InsertValid.class, UpdateValid.class})
    private String dictName;

    private String dictValue;
    private Integer sortNo;
    private Integer status;
    private String remark;
}
