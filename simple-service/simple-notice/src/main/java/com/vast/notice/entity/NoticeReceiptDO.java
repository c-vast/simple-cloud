package com.vast.notice.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.vast.common.base.entity.BaseLogicDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 公告送达与已读状态实体（每个目标用户一条）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_notice_receipt")
public class NoticeReceiptDO extends BaseLogicDO<Long, NoticeReceiptDO> {

    private Long announcementId;
    private Long userId;
    /** 0未读 1已读 */
    private Integer readStatus;
    private Date readTime;
    /** 见 {@link com.vast.notice.enums.PushStatus} */
    private Integer pushStatus;
    private Integer retryCount;
    private Date nextRetryTime;
    private String lastError;
    /** JSON：channel -> {success, error} */
    private String deliveryDetail;
}
