package com.vast.notice.service;

import com.vast.notice.dto.NoticeUserDTO;
import com.vast.notice.entity.NoticeAnnouncementDO;
import com.vast.notice.entity.NoticeReceiptDO;

import java.util.List;
import java.util.Map;

/**
 * 公告推送编排与失败重试服务。
 */
public interface NoticePushService {

    /**
     * 公告发布时向目标用户推送，并持久化各渠道送达结果。
     */
    void dispatch(NoticeAnnouncementDO announcement, List<NoticeReceiptDO> receipts, Map<Long, NoticeUserDTO> users);

    /**
     * 扫描并重试到期的失败推送记录，返回本次处理的记录数。
     */
    int retryFailedPushes();

    /**
     * 管理端手动重试（可按公告或指定送达记录，两者均为 null 时重试全部失败记录）。
     */
    int retryFailedPushes(Long announcementId, Long receiptId);
}
