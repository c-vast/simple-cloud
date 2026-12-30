package com.vast.notice.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.vast.common.base.entity.BaseLogicDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 通知公告主表实体。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_notice_announcement")
public class NoticeAnnouncementDO extends BaseLogicDO<Long, NoticeAnnouncementDO> {

    private String title;
    private String content;
    private String category;
    private Integer priority;
    /** ALL / USER / ROLE / DEPT，见 {@link com.vast.notice.enums.NoticeScopeType} */
    private String scopeType;
    /** JSON 数组字符串，如 [1,2,3]；ALL 时为 null */
    private String scopeTargets;
    /** JSON 数组字符串，如 ["IN_APP","EMAIL"] */
    private String channels;
    /** DRAFT / SCHEDULED / PUBLISHED / REVOKED / EXPIRED */
    private String status;
    private Integer pinned;
    private Date effectiveStart;
    private Date effectiveEnd;
    private Date publishTime;
    private Long publisherId;
    private String publisherName;
    private Integer targetCount;
}
