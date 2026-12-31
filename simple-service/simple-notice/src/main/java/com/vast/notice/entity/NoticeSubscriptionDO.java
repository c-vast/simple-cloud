package com.vast.notice.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.vast.common.base.entity.BaseLogicDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户通知订阅偏好实体。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_notice_subscription")
public class NoticeSubscriptionDO extends BaseLogicDO<Long, NoticeSubscriptionDO> {

    private Long userId;
    /** 公告分类；* 表示全局默认偏好 */
    private String category;
    private Integer enabled;
    private Integer inApp;
    private Integer email;
    private Integer sms;
}
