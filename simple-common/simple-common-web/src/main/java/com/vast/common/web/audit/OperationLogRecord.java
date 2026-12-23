package com.vast.common.web.audit;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 操作审计日志记录（切面、持久化与跨服务上报的数据载体）。
 */
@Data
public class OperationLogRecord implements Serializable {

    private Long id;
    private String operatorId;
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
    private Date createTime;
}
