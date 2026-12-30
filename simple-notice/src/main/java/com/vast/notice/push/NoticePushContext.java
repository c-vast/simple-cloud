package com.vast.notice.push;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 单条公告对单个用户的推送上下文。
 */
@Data
public class NoticePushContext implements Serializable {

    private Long announcementId;
    private String title;
    private String content;
    private String category;
    private Integer priority;
    private Date publishTime;
    private Long userId;
    private String username;
    private String nickname;
    private String email;
    private String mobile;
}
