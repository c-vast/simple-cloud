package com.vast.system.dto;

import com.vast.common.base.dto.BaseDTO;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜单信息（含按钮），支持树形结构。
 */
@Data
public class SysMenuDTO extends BaseDTO<Long> {

    private Integer type;
    private Long parentId;
    private String name;
    private String path;
    private String component;
    private String permission;
    private String icon;
    private Integer sortNo;
    private Integer hidden;
    private Integer status;
    private List<SysMenuDTO> children = new ArrayList<>();
}
