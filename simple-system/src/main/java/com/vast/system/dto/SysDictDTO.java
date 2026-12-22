package com.vast.system.dto;

import com.vast.common.base.dto.BaseDTO;
import lombok.Data;

@Data
public class SysDictDTO extends BaseDTO<Long> {
    private String dictType;
    private String dictCode;
    private String dictName;
    private String dictValue;
    private Integer sortNo;
    private Integer status;
    private String remark;
}
