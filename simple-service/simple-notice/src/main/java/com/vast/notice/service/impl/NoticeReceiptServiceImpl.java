package com.vast.notice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vast.common.web.exception.BusinessException;
import com.vast.common.web.util.I18nUtils;
import com.vast.notice.dto.NoticeMyItemDTO;
import com.vast.notice.entity.NoticeAnnouncementDO;
import com.vast.notice.entity.NoticeReceiptDO;
import com.vast.notice.enums.NoticeStatus;
import com.vast.notice.mapper.NoticeAnnouncementMapper;
import com.vast.notice.mapper.NoticeReceiptMapper;
import com.vast.notice.service.NoticeReceiptService;
import com.vast.notice.support.NoticeAssembler;
import com.vast.notice.vo.NoticeMyQueryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 用户公告查询与已读状态服务实现。
 */
@Service
public class NoticeReceiptServiceImpl implements NoticeReceiptService {

    @Autowired
    private NoticeReceiptMapper receiptMapper;
    @Autowired
    private NoticeAnnouncementMapper announcementMapper;

    @Override
    public Page<NoticeMyItemDTO> pageMyNotices(Long userId, NoticeMyQueryVO queryVO) {
        if (queryVO == null) {
            queryVO = new NoticeMyQueryVO();
        }
        int page = queryVO.getPage() == null || queryVO.getPage() < 1 ? 1 : queryVO.getPage();
        int size = queryVO.getSize() == null || queryVO.getSize() < 1 ? 10 : queryVO.getSize();
        List<Long> visibleIds = visibleAnnouncementIds(queryVO);
        if (visibleIds.isEmpty()) {
            return new Page<>(page, size, 0);
        }
        Page<NoticeReceiptDO> receiptPage = receiptMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<NoticeReceiptDO>()
                        .eq(NoticeReceiptDO::getUserId, userId)
                        .in(NoticeReceiptDO::getAnnouncementId, visibleIds)
                        .eq(queryVO.getReadStatus() != null, NoticeReceiptDO::getReadStatus, queryVO.getReadStatus())
                        .orderByDesc(NoticeReceiptDO::getCreateTime));
        List<NoticeReceiptDO> records = receiptPage.getRecords();
        if (records.isEmpty()) {
            return new Page<>(page, size, receiptPage.getTotal());
        }
        List<Long> announcementIds = records.stream().map(NoticeReceiptDO::getAnnouncementId).collect(Collectors.toList());
        Map<Long, NoticeAnnouncementDO> announcements = announcementMapper.selectBatchIds(announcementIds)
                .stream().collect(Collectors.toMap(NoticeAnnouncementDO::getId, Function.identity(), (a, b) -> a));

        List<NoticeMyItemDTO> items = new ArrayList<>();
        for (NoticeReceiptDO receipt : records) {
            NoticeAnnouncementDO announcement = announcements.get(receipt.getAnnouncementId());
            if (announcement != null) {
                items.add(NoticeAssembler.toMyItemDTO(announcement, receipt));
            }
        }
        items.sort(Comparator.comparingInt((NoticeMyItemDTO item) -> item.getPinned() == null ? 0 : item.getPinned()).reversed()
                .thenComparing(NoticeMyItemDTO::getPriority, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(NoticeMyItemDTO::getPublishTime, Comparator.nullsLast(Comparator.reverseOrder())));
        Page<NoticeMyItemDTO> result = new Page<>(receiptPage.getCurrent(), receiptPage.getSize(), receiptPage.getTotal());
        result.setRecords(items);
        return result;
    }

    @Override
    public long unreadCount(Long userId) {
        List<Long> visibleIds = visibleAnnouncementIds(new NoticeMyQueryVO());
        if (visibleIds.isEmpty()) {
            return 0L;
        }
        return receiptMapper.selectCount(new LambdaQueryWrapper<NoticeReceiptDO>()
                .eq(NoticeReceiptDO::getUserId, userId)
                .in(NoticeReceiptDO::getAnnouncementId, visibleIds)
                .eq(NoticeReceiptDO::getReadStatus, 0));
    }

    @Override
    public void markRead(Long userId, Long announcementId) {
        NoticeReceiptDO receipt = receiptMapper.selectOne(new LambdaQueryWrapper<NoticeReceiptDO>()
                .eq(NoticeReceiptDO::getUserId, userId)
                .eq(NoticeReceiptDO::getAnnouncementId, announcementId));
        if (receipt == null) {
            throw new BusinessException(I18nUtils.msg("notice.not.found"));
        }
        if (!Integer.valueOf(1).equals(receipt.getReadStatus())) {
            receipt.setReadStatus(1);
            receipt.setReadTime(new Date());
            receipt.setUpdateTime(new Date());
            receiptMapper.updateById(receipt);
        }
    }

    @Override
    public int markAllRead(Long userId) {
        List<Long> visibleIds = visibleAnnouncementIds(new NoticeMyQueryVO());
        if (visibleIds.isEmpty()) {
            return 0;
        }
        NoticeReceiptDO update = new NoticeReceiptDO();
        update.setReadStatus(1);
        update.setReadTime(new Date());
        update.setUpdateTime(new Date());
        return receiptMapper.update(update, new LambdaQueryWrapper<NoticeReceiptDO>()
                .eq(NoticeReceiptDO::getUserId, userId)
                .eq(NoticeReceiptDO::getReadStatus, 0)
                .in(NoticeReceiptDO::getAnnouncementId, visibleIds));
    }

    private List<Long> visibleAnnouncementIds(NoticeMyQueryVO queryVO) {
        Date now = new Date();
        LambdaQueryWrapper<NoticeAnnouncementDO> wrapper = new LambdaQueryWrapper<NoticeAnnouncementDO>()
                .select(NoticeAnnouncementDO::getId);
        if (Boolean.TRUE.equals(queryVO.getHistory())) {
            wrapper.in(NoticeAnnouncementDO::getStatus,
                    NoticeStatus.PUBLISHED.getCode(), NoticeStatus.EXPIRED.getCode());
        } else {
            wrapper.eq(NoticeAnnouncementDO::getStatus, NoticeStatus.PUBLISHED.getCode())
                    .and(inner -> inner.isNull(NoticeAnnouncementDO::getEffectiveStart)
                            .or().le(NoticeAnnouncementDO::getEffectiveStart, now))
                    .and(inner -> inner.isNull(NoticeAnnouncementDO::getEffectiveEnd)
                            .or().gt(NoticeAnnouncementDO::getEffectiveEnd, now));
        }
        if (StringUtils.hasText(queryVO.getKeyword())) {
            String keyword = queryVO.getKeyword().trim();
            wrapper.and(inner -> inner.like(NoticeAnnouncementDO::getTitle, keyword)
                    .or().like(NoticeAnnouncementDO::getContent, keyword));
        }
        wrapper.eq(StringUtils.hasText(queryVO.getCategory()), NoticeAnnouncementDO::getCategory, queryVO.getCategory())
                .ge(queryVO.getStartTime() != null, NoticeAnnouncementDO::getPublishTime, queryVO.getStartTime())
                .le(queryVO.getEndTime() != null, NoticeAnnouncementDO::getPublishTime, queryVO.getEndTime())
                .orderByDesc(NoticeAnnouncementDO::getPinned)
                .orderByAsc(NoticeAnnouncementDO::getPriority)
                .orderByDesc(NoticeAnnouncementDO::getPublishTime);
        List<NoticeAnnouncementDO> announcements = announcementMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(announcements)) {
            return Collections.emptyList();
        }
        return announcements.stream().map(NoticeAnnouncementDO::getId).collect(Collectors.toList());
    }
}
