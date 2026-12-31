package com.vast.notice.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 当前登录用户视角的公告条目（公告内容 + 送达/已读状态）。
 */
@Data
public class NoticeMyItemDTO implements Serializable {

    private Long receiptId;
    private Long announcementId;
    private String title;
    private String content;
    private String category;
    private String categoryLabel;
    private Integer priority;
    private String priorityLabel;
    private Integer pinned;
    private List<String> channels;
    private Date effectiveStart;
    private Date effectiveEnd;
    private Date publishTime;
    /** 0未读 1已读 */
    private Integer readStatus;
    private Date readTime;
    /** 见 PushStatus */
    private Integer pushStatus;
}
