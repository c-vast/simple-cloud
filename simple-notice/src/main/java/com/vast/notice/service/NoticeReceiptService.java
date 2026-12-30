package com.vast.notice.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vast.notice.dto.NoticeMyItemDTO;
import com.vast.notice.vo.NoticeMyQueryVO;

/**
 * 用户视角的公告查询与已读状态跟踪。
 */
public interface NoticeReceiptService {

    /** 分页查询我的公告（默认仅当前有效公告，history=true 时含已过期公告） */
    Page<NoticeMyItemDTO> pageMyNotices(Long userId, NoticeMyQueryVO queryVO);

    /** 当前有效公告的未读数 */
    long unreadCount(Long userId);

    /** 标记单条公告已读 */
    void markRead(Long userId, Long announcementId);

    /** 标记全部有效公告已读，返回本次更新的条数 */
    int markAllRead(Long userId);
}
