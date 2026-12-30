package com.vast.notice.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 公告送达、阅读与推送统计。
 */
@Data
public class NoticeStatsDTO implements Serializable {

    private Long announcementId;
    private long targetCount;
    private long readCount;
    private long unreadCount;
    private long pushSuccessCount;
    private long pushFailedCount;
    private long pushExhaustedCount;
    private long pushSkippedCount;
}
