package com.vast.notice.vo;

import lombok.Data;

import java.util.Date;

/**
 * 管理端公告分页检索条件。
 */
@Data
public class NoticeQueryVO {

    private Integer page;
    private Integer size;
    /** 匹配标题或正文 */
    private String keyword;
    private String category;
    private Integer priority;
    private String status;
    private String scopeType;
    private Long publisherId;
    private Date startTime;
    private Date endTime;
}
