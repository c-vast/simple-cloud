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
    /** 邮件主题前缀，为空时不添加前缀；公告推送默认使用【通知公告】 */
    private String subjectPrefix = "【通知公告】";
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
