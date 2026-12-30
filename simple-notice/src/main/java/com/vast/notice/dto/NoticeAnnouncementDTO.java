package com.vast.notice.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 管理端公告视图。
 */
@Data
public class NoticeAnnouncementDTO implements Serializable {

    private Long id;
    private String title;
    private String content;
    private String category;
    private String categoryLabel;
    private Integer priority;
    private String priorityLabel;
    private String scopeType;
    private List<Long> scopeTargets;
    private List<String> channels;
    private String status;
    private String statusLabel;
    private Integer pinned;
    private Date effectiveStart;
    private Date effectiveEnd;
    private Date publishTime;
    private Long publisherId;
    private String publisherName;
    private Integer targetCount;
    private Date createTime;
    private Date updateTime;
}
