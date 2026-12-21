package com.vast.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.vast.common.base.entity.BaseLogicDO;
import lombok.Data;

/**
 * 系统部门（树形结构）。
 */
@Data
@TableName("t_sys_dept")
public class SysDeptDO extends BaseLogicDO<Long, SysDeptDO> {

    /** 父级部门ID，顶级为0 */
    private Long parentId;

    /** 部门名称 */
    private String deptName;

    /** 显示顺序 */
    private Integer sortNo;

    /** 负责人 */
    private String leader;

    /** 联系电话 */
    private String phone;

    /** 状态：1-正常，0-停用 */
    private Integer status;
}
