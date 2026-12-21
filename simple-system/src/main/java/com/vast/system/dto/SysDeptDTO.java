package com.vast.system.dto;

import com.vast.common.base.dto.BaseDTO;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 部门信息，支持树形结构。
 */
@Data
public class SysDeptDTO extends BaseDTO<Long> {

    private Long parentId;
    private String deptName;
    private Integer sortNo;
    private String leader;
    private String phone;
    private Integer status;
    private List<SysDeptDTO> children = new ArrayList<>();
}
