package com.vast.system.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 统一操作审计日志实体（simple_sys.t_sys_operation_log）。
 */
@Data
@TableName("t_sys_operation_log")
public class SysOperationLogDO implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long operatorId;
    private String operator;
    private String ip;
    private String method;
    private String uri;
    private String module;
    private String action;
    private String params;
    private Boolean success;
    private String error;
    private Long costMs;
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;
}
