package com.vast.notice.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vast.notice.dto.NoticeAnnouncementDTO;
import com.vast.notice.dto.NoticeStatsDTO;
import com.vast.notice.vo.NoticeQueryVO;
import com.vast.notice.vo.NoticeSaveVO;

/**
 * 通知公告管理（创建、编辑、删除、发布、撤回、检索与统计）。
 */
public interface NoticeAnnouncementService {

    Long create(NoticeSaveVO vo);

    void update(NoticeSaveVO vo);

    void remove(Long id);

    /** 发布公告或设置定时发布，返回操作提示消息 */
    String publish(Long id);

    void revoke(Long id);

    /** 将到点的待发布公告激活并推送 */
    int activateScheduled();

    /** 将超过有效期的已发布公告标记为已过期 */
    int expirePublished();

    NoticeAnnouncementDTO getById(Long id);

    Page<NoticeAnnouncementDTO> page(NoticeQueryVO queryVO);

    NoticeStatsDTO stats(Long id);

    /** 手动触发失败推送重试 */
    int retryPush(Long announcementId, Long receiptId);
}
