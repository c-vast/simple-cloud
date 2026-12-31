package com.vast.notice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vast.common.util.IdUtils;
import com.vast.common.web.context.BaseContextHandler;
import com.vast.common.web.exception.BusinessException;
import com.vast.common.web.util.I18nUtils;
import com.vast.notice.dto.NoticeAnnouncementDTO;
import com.vast.notice.dto.NoticeRealtimeEventDTO;
import com.vast.notice.dto.NoticeStatsDTO;
import com.vast.notice.dto.NoticeUserDTO;
import com.vast.notice.entity.NoticeAnnouncementDO;
import com.vast.notice.entity.NoticeReceiptDO;
import com.vast.notice.enums.NoticeCategory;
import com.vast.notice.enums.NoticeChannel;
import com.vast.notice.enums.NoticePriority;
import com.vast.notice.enums.NoticeScopeType;
import com.vast.notice.enums.NoticeStatus;
import com.vast.notice.enums.PushStatus;
import com.vast.notice.mapper.NoticeAnnouncementMapper;
import com.vast.notice.mapper.NoticeReceiptMapper;
import com.vast.notice.realtime.NoticeRealtimePublisher;
import com.vast.notice.service.NoticeAnnouncementService;
import com.vast.notice.service.NoticePushService;
import com.vast.notice.support.NoticeAssembler;
import com.vast.notice.support.NoticeTargetResolver;
import com.vast.notice.util.NoticeJsonUtils;
import com.vast.notice.vo.NoticeQueryVO;
import com.vast.notice.vo.NoticeSaveVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 通知公告管理服务实现。
 */
@Slf4j
@Service
public class NoticeAnnouncementServiceImpl implements NoticeAnnouncementService {

    private static final int DB_BATCH_SIZE = 200;
    private static final int SUMMARY_MAX_LENGTH = 120;

    @Autowired
    private NoticeAnnouncementMapper announcementMapper;
    @Autowired
    private NoticeReceiptMapper receiptMapper;
    @Autowired
    private NoticeTargetResolver targetResolver;
    @Autowired
    private NoticePushService pushService;
    @Autowired
    private NoticeRealtimePublisher realtimePublisher;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(NoticeSaveVO vo) {
        NoticeAnnouncementDO entity = buildEntity(vo, new NoticeAnnouncementDO());
        entity.setId(IdUtils.getSnowflakeId());
        entity.setStatus(NoticeStatus.DRAFT.getCode());
        entity.setTargetCount(0);
        fillPublisher(entity);
        if (announcementMapper.insert(entity) != 1) {
            throw new BusinessException(I18nUtils.msg("result.code.FAILURE"));
        }
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(NoticeSaveVO vo) {
        NoticeAnnouncementDO entity = announcementMapper.selectById(vo.getId());
        if (entity == null) {
            throw new BusinessException(I18nUtils.msg("notice.not.found"));
        }
        if (!NoticeStatus.DRAFT.getCode().equals(entity.getStatus())) {
            throw new BusinessException(I18nUtils.msg("notice.not.editable"));
        }
        buildEntity(vo, entity);
        announcementMapper.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(Long id) {
        NoticeAnnouncementDO entity = announcementMapper.selectById(id);
        if (entity == null) {
            return;
        }
        Set<Long> userIds = receiptMapper.selectList(
                        new LambdaQueryWrapper<NoticeReceiptDO>()
                                .select(NoticeReceiptDO::getUserId)
                                .eq(NoticeReceiptDO::getAnnouncementId, id))
                .stream().map(NoticeReceiptDO::getUserId).collect(Collectors.toSet());
        announcementMapper.deleteById(id);
        receiptMapper.delete(new LambdaQueryWrapper<NoticeReceiptDO>().eq(NoticeReceiptDO::getAnnouncementId, id));
        publishRevokeEvent(entity, userIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String publish(Long id) {
        NoticeAnnouncementDO entity = announcementMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(I18nUtils.msg("notice.not.found"));
        }
        if (!NoticeStatus.DRAFT.getCode().equals(entity.getStatus())
                && !NoticeStatus.SCHEDULED.getCode().equals(entity.getStatus())) {
            throw new BusinessException(I18nUtils.msg("notice.not.publishable"));
        }
        Date now = new Date();
        if (entity.getEffectiveStart() != null && entity.getEffectiveStart().after(now)) {
            entity.setStatus(NoticeStatus.SCHEDULED.getCode());
            entity.setPublishTime(null);
            announcementMapper.updateById(entity);
            return I18nUtils.msg("notice.schedule.success");
        }
        activate(entity, now);
        return I18nUtils.msg("notice.publish.success");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void revoke(Long id) {
        NoticeAnnouncementDO entity = announcementMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(I18nUtils.msg("notice.not.found"));
        }
        if (!NoticeStatus.PUBLISHED.getCode().equals(entity.getStatus())
                && !NoticeStatus.SCHEDULED.getCode().equals(entity.getStatus())) {
            throw new BusinessException(I18nUtils.msg("notice.not.revokable"));
        }
        entity.setStatus(NoticeStatus.REVOKED.getCode());
        announcementMapper.updateById(entity);
        Set<Long> userIds = receiptMapper.selectList(
                        new LambdaQueryWrapper<NoticeReceiptDO>()
                                .select(NoticeReceiptDO::getUserId)
                                .eq(NoticeReceiptDO::getAnnouncementId, id))
                .stream().map(NoticeReceiptDO::getUserId).collect(Collectors.toSet());
        publishRevokeEvent(entity, userIds);
    }

    @Override
    public int activateScheduled() {
        Date now = new Date();
        List<NoticeAnnouncementDO> scheduled = announcementMapper.selectList(
                new LambdaQueryWrapper<NoticeAnnouncementDO>()
                        .eq(NoticeAnnouncementDO::getStatus, NoticeStatus.SCHEDULED.getCode())
                        .and(wrapper -> wrapper.isNull(NoticeAnnouncementDO::getEffectiveStart)
                                .or().le(NoticeAnnouncementDO::getEffectiveStart, now)));
        int count = 0;
        for (NoticeAnnouncementDO entity : scheduled) {
            try {
                activate(entity, now);
                count++;
            } catch (Exception e) {
                log.error("定时发布公告失败, announcementId={}", entity.getId(), e);
            }
        }
        return count;
    }

    @Override
    public int expirePublished() {
        Date now = new Date();
        NoticeAnnouncementDO update = new NoticeAnnouncementDO();
        update.setStatus(NoticeStatus.EXPIRED.getCode());
        return announcementMapper.update(update, new LambdaQueryWrapper<NoticeAnnouncementDO>()
                .eq(NoticeAnnouncementDO::getStatus, NoticeStatus.PUBLISHED.getCode())
                .isNotNull(NoticeAnnouncementDO::getEffectiveEnd)
                .lt(NoticeAnnouncementDO::getEffectiveEnd, now));
    }

    @Override
    public NoticeAnnouncementDTO getById(Long id) {
        return NoticeAssembler.toAnnouncementDTO(announcementMapper.selectById(id));
    }

    @Override
    public Page<NoticeAnnouncementDTO> page(NoticeQueryVO queryVO) {
        if (queryVO == null) {
            queryVO = new NoticeQueryVO();
        }
        int page = queryVO.getPage() == null || queryVO.getPage() < 1 ? 1 : queryVO.getPage();
        int size = queryVO.getSize() == null || queryVO.getSize() < 1 ? 10 : queryVO.getSize();
        Page<NoticeAnnouncementDO> doPage = announcementMapper.selectPage(
                new Page<>(page, size), buildAdminWrapper(queryVO));
        Page<NoticeAnnouncementDTO> result = new Page<>(doPage.getCurrent(), doPage.getSize(), doPage.getTotal());
        result.setRecords(doPage.getRecords().stream()
                .map(NoticeAssembler::toAnnouncementDTO)
                .collect(Collectors.toList()));
        return result;
    }

    @Override
    public NoticeStatsDTO stats(Long id) {
        NoticeAnnouncementDO entity = announcementMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(I18nUtils.msg("notice.not.found"));
        }
        List<NoticeReceiptDO> receipts = receiptMapper.selectList(
                new LambdaQueryWrapper<NoticeReceiptDO>()
                        .select(NoticeReceiptDO::getReadStatus, NoticeReceiptDO::getPushStatus)
                        .eq(NoticeReceiptDO::getAnnouncementId, id));
        NoticeStatsDTO dto = new NoticeStatsDTO();
        dto.setAnnouncementId(id);
        dto.setTargetCount(entity.getTargetCount() == null ? receipts.size() : entity.getTargetCount());
        for (NoticeReceiptDO receipt : receipts) {
            if (Integer.valueOf(1).equals(receipt.getReadStatus())) {
                dto.setReadCount(dto.getReadCount() + 1);
            } else {
                dto.setUnreadCount(dto.getUnreadCount() + 1);
            }
            Integer pushStatus = receipt.getPushStatus();
            if (pushStatus == null) {
                continue;
            }
            if (pushStatus == PushStatus.SUCCESS.getCode()) {
                dto.setPushSuccessCount(dto.getPushSuccessCount() + 1);
            } else if (pushStatus == PushStatus.FAILED.getCode()) {
                dto.setPushFailedCount(dto.getPushFailedCount() + 1);
            } else if (pushStatus == PushStatus.EXHAUSTED.getCode()) {
                dto.setPushExhaustedCount(dto.getPushExhaustedCount() + 1);
            } else if (pushStatus == PushStatus.SKIPPED.getCode()) {
                dto.setPushSkippedCount(dto.getPushSkippedCount() + 1);
            }
        }
        return dto;
    }

    @Override
    public int retryPush(Long announcementId, Long receiptId) {
        return pushService.retryFailedPushes(announcementId, receiptId);
    }

    /** 激活公告：解析范围 -> 落送达记录 -> 更新状态 -> 即时推送 */
    void activate(NoticeAnnouncementDO entity, Date now) {
        List<NoticeUserDTO> targets = targetResolver.resolve(entity.getScopeType(),
                NoticeJsonUtils.parseLongList(entity.getScopeTargets()));
        Map<Long, NoticeUserDTO> users = new HashMap<>();
        Set<Long> distinctIds = new LinkedHashSet<>();
        for (NoticeUserDTO user : targets) {
            if (user.getId() != null && distinctIds.add(user.getId())) {
                users.put(user.getId(), user);
            }
        }
        List<NoticeReceiptDO> receipts = new ArrayList<>(distinctIds.size());
        for (Long userId : distinctIds) {
            NoticeReceiptDO receipt = new NoticeReceiptDO();
            receipt.setId(IdUtils.getSnowflakeId());
            receipt.setAnnouncementId(entity.getId());
            receipt.setUserId(userId);
            receipt.setReadStatus(0);
            receipt.setPushStatus(PushStatus.PENDING.getCode());
            receipt.setRetryCount(0);
            receipts.add(receipt);
        }
        for (int i = 0; i < receipts.size(); i += DB_BATCH_SIZE) {
            List<NoticeReceiptDO> batch = receipts.subList(i, Math.min(i + DB_BATCH_SIZE, receipts.size()));
            batch.forEach(receiptMapper::insert);
        }
        entity.setStatus(NoticeStatus.PUBLISHED.getCode());
        entity.setPublishTime(now);
        entity.setTargetCount(receipts.size());
        announcementMapper.updateById(entity);
        pushService.dispatch(entity, receipts, users);
    }

    private NoticeAnnouncementDO buildEntity(NoticeSaveVO vo, NoticeAnnouncementDO entity) {
        if (!NoticeCategory.contains(vo.getCategory())) {
            throw new BusinessException(I18nUtils.msg("notice.category.invalid"));
        }
        if (!NoticePriority.contains(vo.getPriority())) {
            throw new BusinessException(I18nUtils.msg("notice.priority.invalid"));
        }
        if (!NoticeScopeType.contains(vo.getScopeType())) {
            throw new BusinessException(I18nUtils.msg("notice.scope.invalid"));
        }
        if (!NoticeScopeType.ALL.getCode().equals(vo.getScopeType()) && CollectionUtils.isEmpty(vo.getScopeTargets())) {
            throw new BusinessException(I18nUtils.msg("notice.targets.empty"));
        }
        if (CollectionUtils.isEmpty(vo.getChannels())) {
            throw new BusinessException(I18nUtils.msg("notice.channels.invalid"));
        }
        Set<String> channelSet = new LinkedHashSet<>();
        for (String channel : vo.getChannels()) {
            if (!NoticeChannel.contains(channel)) {
                throw new BusinessException(I18nUtils.msg("notice.channels.invalid"));
            }
            channelSet.add(channel);
        }
        if (channelSet.isEmpty()) {
            throw new BusinessException(I18nUtils.msg("notice.channels.invalid"));
        }
        Date now = new Date();
        if (vo.getEffectiveStart() != null && vo.getEffectiveEnd() != null
                && vo.getEffectiveEnd().before(vo.getEffectiveStart())) {
            throw new BusinessException(I18nUtils.msg("notice.time.invalid"));
        }
        if (vo.getEffectiveEnd() != null && vo.getEffectiveEnd().before(now)) {
            throw new BusinessException(I18nUtils.msg("notice.time.invalid"));
        }
        entity.setTitle(vo.getTitle().trim());
        entity.setContent(vo.getContent());
        entity.setCategory(vo.getCategory());
        entity.setPriority(vo.getPriority());
        entity.setScopeType(vo.getScopeType());
        entity.setScopeTargets(NoticeScopeType.ALL.getCode().equals(vo.getScopeType())
                ? null : NoticeJsonUtils.toJson(new HashSet<>(vo.getScopeTargets())));
        entity.setChannels(NoticeJsonUtils.toJson(new ArrayList<>(channelSet)));
        entity.setPinned(Integer.valueOf(1).equals(vo.getPinned()) ? 1 : 0);
        entity.setEffectiveStart(vo.getEffectiveStart());
        entity.setEffectiveEnd(vo.getEffectiveEnd());
        return entity;
    }

    private LambdaQueryWrapper<NoticeAnnouncementDO> buildAdminWrapper(NoticeQueryVO queryVO) {
        LambdaQueryWrapper<NoticeAnnouncementDO> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(queryVO.getKeyword())) {
            String keyword = queryVO.getKeyword().trim();
            wrapper.and(inner -> inner.like(NoticeAnnouncementDO::getTitle, keyword)
                    .or().like(NoticeAnnouncementDO::getContent, keyword));
        }
        return wrapper
                .eq(StringUtils.hasText(queryVO.getCategory()), NoticeAnnouncementDO::getCategory, queryVO.getCategory())
                .eq(queryVO.getPriority() != null, NoticeAnnouncementDO::getPriority, queryVO.getPriority())
                .eq(StringUtils.hasText(queryVO.getStatus()), NoticeAnnouncementDO::getStatus, queryVO.getStatus())
                .eq(StringUtils.hasText(queryVO.getScopeType()), NoticeAnnouncementDO::getScopeType, queryVO.getScopeType())
                .eq(queryVO.getPublisherId() != null, NoticeAnnouncementDO::getPublisherId, queryVO.getPublisherId())
                .ge(queryVO.getStartTime() != null, NoticeAnnouncementDO::getPublishTime, queryVO.getStartTime())
                .le(queryVO.getEndTime() != null, NoticeAnnouncementDO::getPublishTime, queryVO.getEndTime())
                .orderByDesc(NoticeAnnouncementDO::getPinned)
                .orderByDesc(NoticeAnnouncementDO::getPublishTime)
                .orderByDesc(NoticeAnnouncementDO::getCreateTime);
    }

    private void fillPublisher(NoticeAnnouncementDO entity) {
        Object userId = BaseContextHandler.get(BaseContextHandler.KEY_CURRENT_USER_ID);
        if (userId != null) {
            try {
                entity.setPublisherId(Long.valueOf(String.valueOf(userId)));
            } catch (NumberFormatException ignored) {
                // 内部调用未携带合法用户ID时留空
            }
        }
        Object username = BaseContextHandler.get(BaseContextHandler.KEY_CURRENT_USER);
        if (username != null) {
            entity.setPublisherName(String.valueOf(username));
        }
    }

    private void publishRevokeEvent(NoticeAnnouncementDO entity, Set<Long> userIds) {
        if (NoticeScopeType.ALL.getCode().equals(entity.getScopeType())) {
            realtimePublisher.publish(buildRevokeEvent(entity, null));
            return;
        }
        if (userIds == null || userIds.isEmpty()) {
            return;
        }
        for (Long userId : userIds) {
            realtimePublisher.publish(buildRevokeEvent(entity, userId));
        }
    }

    private NoticeRealtimeEventDTO buildRevokeEvent(NoticeAnnouncementDO entity, Long userId) {
        NoticeRealtimeEventDTO event = new NoticeRealtimeEventDTO();
        event.setEventType(NoticeRealtimeEventDTO.TYPE_REVOKE);
        event.setAnnouncementId(entity.getId());
        event.setUserId(userId);
        event.setTitle(entity.getTitle());
        event.setSummary(NoticeJsonUtils.summarize(entity.getContent(), SUMMARY_MAX_LENGTH));
        event.setCategory(entity.getCategory());
        event.setPriority(entity.getPriority());
        event.setTimestamp(new Date());
        return event;
    }
}
