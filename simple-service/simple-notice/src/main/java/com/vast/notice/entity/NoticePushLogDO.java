package com.vast.notice.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.vast.common.base.entity.BaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 公告渠道推送尝试日志实体（追加写，不逻辑删除）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_notice_push_log")
public class NoticePushLogDO extends BaseDO<Long, NoticePushLogDO> {

    private Long announcementId;
    private Long receiptId;
    private Long userId;
    private String channel;
    private Integer attempt;
    private Boolean success;
    private String error;
}
