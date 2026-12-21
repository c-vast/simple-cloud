package com.vast.system.vo;

import com.vast.common.annotation.valid.InsertValid;
import com.vast.common.annotation.valid.UpdateValid;
import com.vast.common.base.vo.BaseVO;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 菜单（含目录、按钮）请求对象。
 */
@Data
public class SysMenuVO extends BaseVO<Long> {

    @NotNull(message = "菜单类型不能为空", groups = {InsertValid.class, UpdateValid.class})
    private Integer type;

    private Long parentId;

    @NotBlank(message = "菜单名称不能为空", groups = {InsertValid.class, UpdateValid.class})
    private String name;

    private String path;
    private String component;
    private String permission;
    private String icon;
    private Integer sortNo;
    private Integer hidden;
    private Integer status;
}
