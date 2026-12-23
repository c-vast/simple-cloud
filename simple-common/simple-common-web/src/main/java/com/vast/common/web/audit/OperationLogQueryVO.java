package com.vast.common.web.audit;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * 操作审计日志查询条件（跨服务共用，供前端操作日志页面筛选）。
 *
 * <p>筛选示例：
 * {@code GET /api/systems/sysOperationLog/list?page=1&size=10&operator=admin&module=用户管理&success=true&startTime=2026-01-01 00:00:00&endTime=2026-12-31 23:59:59}
 */
@Data
public class OperationLogQueryVO implements Serializable {

    /** 页码，默认 1 */
    private Integer page;

    /** 每页条数，默认 10 */
    private Integer size;

    /** 操作人ID（精确） */
    private Long operatorId;

    /** 操作人账号（模糊） */
    private String operator;

    /** 操作模块（精确，如 用户管理） */
    private String module;

    /** 操作动作（精确，如 删除用户） */
    private String action;

    /** 请求URI（模糊） */
    private String uri;

    /** 客户端IP（精确） */
    private String ip;

    /** 是否成功：true=成功, false=失败 */
    private Boolean success;

    /** 开始时间 */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    /** 结束时间 */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;
}
