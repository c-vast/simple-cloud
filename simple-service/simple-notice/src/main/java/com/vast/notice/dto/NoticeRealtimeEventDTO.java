package com.vast.notice.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 即时推送事件，经 Redis Pub/Sub 广播后由 SSE 推送给在线用户。
 */
@Data
public class NoticeRealtimeEventDTO implements Serializable {

    /** PUSH 新公告送达 / REVOKE 公告撤回 */
    private String eventType;
    private Long announcementId;
    /** 目标用户ID，null 表示广播 */
    private Long userId;
    private String title;
    /** 正文摘要，避免 SSE 载荷过大 */
    private String summary;
    private String category;
    private Integer priority;
    private Date publishTime;
    private Date timestamp;

    public static final String TYPE_PUSH = "PUSH";
    public static final String TYPE_REVOKE = "REVOKE";
}
