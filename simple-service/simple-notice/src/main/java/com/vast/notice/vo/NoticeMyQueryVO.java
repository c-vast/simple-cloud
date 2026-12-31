package com.vast.notice.vo;

import lombok.Data;

import java.util.Date;

/**
 * 用户端「我的公告」分页检索条件。
 */
@Data
public class NoticeMyQueryVO {

    private Integer page;
    private Integer size;
    /** 匹配标题或正文 */
    private String keyword;
    private String category;
    /** 0未读 1已读 */
    private Integer readStatus;
    /** true 时包含已过期/已撤回的历史公告，默认仅查询当前有效公告 */
    private Boolean history;
    private Date startTime;
    private Date endTime;
}
