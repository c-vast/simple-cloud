package com.vast.notice.support;

import com.vast.notice.dto.NoticeAnnouncementDTO;
import com.vast.notice.dto.NoticeMyItemDTO;
import com.vast.notice.entity.NoticeAnnouncementDO;
import com.vast.notice.entity.NoticeReceiptDO;
import com.vast.notice.enums.NoticeCategory;
import com.vast.notice.enums.NoticePriority;
import com.vast.notice.enums.NoticeStatus;
import com.vast.notice.util.NoticeJsonUtils;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * 公告 DO 与视图 DTO 的转换器。
 */
public final class NoticeAssembler {

    private NoticeAssembler() {
    }

    public static NoticeAnnouncementDTO toAnnouncementDTO(NoticeAnnouncementDO entity) {
        if (entity == null) {
            return null;
        }
        NoticeAnnouncementDTO dto = new NoticeAnnouncementDTO();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setContent(entity.getContent());
        dto.setCategory(entity.getCategory());
        dto.setCategoryLabel(label(NoticeCategory.values(), entity.getCategory()));
        dto.setPriority(entity.getPriority());
        NoticePriority priority = Arrays.stream(NoticePriority.values())
                .filter(item -> item.getCode() == (entity.getPriority() == null ? -1 : entity.getPriority()))
                .findFirst().orElse(null);
        dto.setPriorityLabel(priority == null ? "" : priority.getLabel());
        dto.setScopeType(entity.getScopeType());
        dto.setScopeTargets(NoticeJsonUtils.parseLongList(entity.getScopeTargets()));
        dto.setChannels(NoticeJsonUtils.parseStringList(entity.getChannels()));
        dto.setStatus(entity.getStatus());
        dto.setStatusLabel(label(NoticeStatus.values(), entity.getStatus()));
        dto.setPinned(entity.getPinned());
        dto.setEffectiveStart(entity.getEffectiveStart());
        dto.setEffectiveEnd(entity.getEffectiveEnd());
        dto.setPublishTime(entity.getPublishTime());
        dto.setPublisherId(entity.getPublisherId());
        dto.setPublisherName(entity.getPublisherName());
        dto.setTargetCount(entity.getTargetCount());
        dto.setCreateTime(entity.getCreateTime());
        dto.setUpdateTime(entity.getUpdateTime());
        return dto;
    }

    public static NoticeMyItemDTO toMyItemDTO(NoticeAnnouncementDO announcement, NoticeReceiptDO receipt) {
        NoticeMyItemDTO dto = new NoticeMyItemDTO();
        dto.setReceiptId(receipt.getId());
        dto.setAnnouncementId(announcement.getId());
        dto.setTitle(announcement.getTitle());
        dto.setContent(announcement.getContent());
        dto.setCategory(announcement.getCategory());
        dto.setCategoryLabel(label(NoticeCategory.values(), announcement.getCategory()));
        dto.setPriority(announcement.getPriority());
        NoticePriority priority = Arrays.stream(NoticePriority.values())
                .filter(item -> item.getCode() == (announcement.getPriority() == null ? -1 : announcement.getPriority()))
                .findFirst().orElse(null);
        dto.setPriorityLabel(priority == null ? "" : priority.getLabel());
        dto.setPinned(announcement.getPinned());
        dto.setChannels(NoticeJsonUtils.parseStringList(announcement.getChannels()));
        dto.setEffectiveStart(announcement.getEffectiveStart());
        dto.setEffectiveEnd(announcement.getEffectiveEnd());
        dto.setPublishTime(announcement.getPublishTime());
        dto.setReadStatus(receipt.getReadStatus());
        dto.setReadTime(receipt.getReadTime());
        dto.setPushStatus(receipt.getPushStatus());
        return dto;
    }

    private static String label(Object[] values, String code) {
        for (Object value : values) {
            if (value instanceof NoticeCategory && ((NoticeCategory) value).getCode().equals(code)) {
                return ((NoticeCategory) value).getLabel();
            }
            if (value instanceof NoticeStatus && ((NoticeStatus) value).getCode().equals(code)) {
                return ((NoticeStatus) value).getLabel();
            }
        }
        return code == null ? "" : code;
    }

    public static String joinErrors(java.util.Collection<String> errors) {
        return errors.stream().filter(s -> s != null && !s.isEmpty()).collect(Collectors.joining("; "));
    }
}
