package com.vast.notice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vast.common.util.IdUtils;
import com.vast.notice.dto.NoticeChannelResult;
import com.vast.notice.dto.NoticeUserDTO;
import com.vast.notice.entity.NoticeAnnouncementDO;
import com.vast.notice.entity.NoticePushLogDO;
import com.vast.notice.entity.NoticeReceiptDO;
import com.vast.notice.enums.NoticeChannel;
import com.vast.notice.enums.NoticeStatus;
import com.vast.notice.enums.PushStatus;
import com.vast.notice.mapper.NoticeAnnouncementMapper;
import com.vast.notice.mapper.NoticePushLogMapper;
import com.vast.notice.mapper.NoticeReceiptMapper;
import com.vast.notice.push.NoticeChannelSender;
import com.vast.notice.push.NoticePushContext;
import com.vast.notice.service.NoticePushService;
import com.vast.notice.service.NoticeSubscriptionService;
import com.vast.notice.support.NoticeAssembler;
import com.vast.notice.support.NoticeTargetResolver;
import com.vast.notice.util.NoticeJsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 公告推送编排实现：按订阅偏好过滤渠道、记录每次尝试、指数退避重试。
 */
@Slf4j
@Service
public class NoticePushServiceImpl implements NoticePushService {

    private static final int DB_BATCH_SIZE = 200;

    @Autowired
    private NoticeReceiptMapper receiptMapper;
    @Autowired
    private NoticeAnnouncementMapper announcementMapper;
    @Autowired
    private NoticePushLogMapper pushLogMapper;
    @Autowired
    private NoticeSubscriptionService subscriptionService;
    @Autowired
    private NoticeTargetResolver targetResolver;
    @Autowired
    private List<NoticeChannelSender> channelSenders;

    @Value("${notice.push.retry.max-attempts:5}")
    private int maxAttempts;
    @Value("${notice.push.retry.base-seconds:60}")
    private long baseRetrySeconds;
    @Value("${notice.push.retry.max-interval-seconds:1800}")
    private long maxRetryIntervalSeconds;
    @Value("${notice.push.retry.batch-size:200}")
    private int retryBatchSize;

    @Override
    public void dispatch(NoticeAnnouncementDO announcement, List<NoticeReceiptDO> receipts, Map<Long, NoticeUserDTO> users) {
        if (announcement == null || CollectionUtils.isEmpty(receipts)) {
            return;
        }
        Map<String, NoticeChannelSender> senders = senderMap();
        List<String> channelCodes = NoticeJsonUtils.parseStringList(announcement.getChannels());
        int attempt = 1;
        List<NoticePushLogDO> pushLogs = new ArrayList<>();

        for (NoticeReceiptDO receipt : receipts) {
            NoticeUserDTO user = users == null ? null : users.get(receipt.getUserId());
            Map<String, NoticeChannelResult> detail = new LinkedHashMap<>();
            List<String> errors = new ArrayList<>();
            for (String code : channelCodes) {
                NoticeChannel channel = safeChannel(code);
                if (channel == null) {
                    continue;
                }
                if (!subscriptionService.isChannelAllowed(receipt.getUserId(), announcement.getCategory(), channel)) {
                    continue;
                }
                NoticeChannelResult result = trySend(senders, channel, buildContext(announcement, user, receipt.getUserId()));
                detail.put(code, result);
                if (!result.isSuccess()) {
                    errors.add(code + ": " + result.getError());
                }
                pushLogs.add(buildPushLog(announcement.getId(), receipt.getId(), receipt.getUserId(), code, attempt, result));
            }
            applyReceiptResult(receipt, attempt, detail, errors);
        }

        saveReceipts(receipts);
        savePushLogs(pushLogs);
    }

    @Override
    public int retryFailedPushes() {
        Date now = new Date();
        List<NoticeReceiptDO> due = receiptMapper.selectList(new LambdaQueryWrapper<NoticeReceiptDO>()
                .eq(NoticeReceiptDO::getPushStatus, PushStatus.FAILED.getCode())
                .and(wrapper -> wrapper.le(NoticeReceiptDO::getNextRetryTime, now)
                        .or().isNull(NoticeReceiptDO::getNextRetryTime))
                .orderByAsc(NoticeReceiptDO::getNextRetryTime)
                .last("LIMIT " + Math.max(1, retryBatchSize)));
        if (CollectionUtils.isEmpty(due)) {
            return 0;
        }
        Map<Long, NoticeUserDTO> users = activeUserMap();
        Map<Long, NoticeAnnouncementDO> announcements = new HashMap<>();
        int processed = 0;
        for (NoticeReceiptDO receipt : due) {
            NoticeAnnouncementDO announcement = announcements.computeIfAbsent(receipt.getAnnouncementId(), announcementMapper::selectById);
            if (announcement == null || !NoticeStatus.PUBLISHED.getCode().equals(announcement.getStatus())) {
                markStopped(receipt, "公告已撤回、过期或不存在，停止重试");
                receiptMapper.updateById(receipt);
                processed++;
                continue;
            }
            if (retryOne(receipt, announcement, users, false)) {
                processed++;
            }
        }
        return processed;
    }

    @Override
    public int retryFailedPushes(Long announcementId, Long receiptId) {
        List<NoticeReceiptDO> targets;
        LambdaQueryWrapper<NoticeReceiptDO> wrapper = new LambdaQueryWrapper<NoticeReceiptDO>()
                .in(NoticeReceiptDO::getPushStatus,
                        PushStatus.FAILED.getCode(), PushStatus.EXHAUSTED.getCode());
        if (receiptId != null) {
            wrapper.eq(NoticeReceiptDO::getId, receiptId);
        }
        if (announcementId != null) {
            wrapper.eq(NoticeReceiptDO::getAnnouncementId, announcementId);
        }
        targets = receiptMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(targets)) {
            return 0;
        }
        Map<Long, NoticeUserDTO> users = activeUserMap();
        Map<Long, NoticeAnnouncementDO> announcements = new HashMap<>();
        int processed = 0;
        for (NoticeReceiptDO receipt : targets) {
            NoticeAnnouncementDO announcement = announcements.computeIfAbsent(receipt.getAnnouncementId(), announcementMapper::selectById);
            if (announcement == null || !NoticeStatus.PUBLISHED.getCode().equals(announcement.getStatus())) {
                markStopped(receipt, "公告已撤回、过期或不存在，停止重试");
                receiptMapper.updateById(receipt);
                processed++;
                continue;
            }
            if (retryOne(receipt, announcement, users, true)) {
                processed++;
            }
        }
        return processed;
    }

    /**
     * 重试单条送达记录中失败的渠道；force=true 时忽略退避时间并重置重试计数。
     */
    boolean retryOne(NoticeReceiptDO receipt, NoticeAnnouncementDO announcement,
                     Map<Long, NoticeUserDTO> users, boolean force) {
        NoticeUserDTO user = users == null ? null : users.get(receipt.getUserId());
        if (user == null) {
            markStopped(receipt, "用户不存在或已停用，停止重试");
            receiptMapper.updateById(receipt);
            return false;
        }
        int attempt = (receipt.getRetryCount() == null ? 0 : receipt.getRetryCount()) + 1;
        if (force && PushStatus.EXHAUSTED.getCode() == (receipt.getPushStatus() == null ? -1 : receipt.getPushStatus())) {
            receipt.setRetryCount(0);
            attempt = 1;
        }
        Map<String, NoticeChannelSender> senders = senderMap();
        Map<String, NoticeChannelResult> detail = NoticeJsonUtils.parseDeliveryDetail(receipt.getDeliveryDetail());
        List<String> configuredChannels = NoticeJsonUtils.parseStringList(announcement.getChannels());
        List<NoticeChannelResult> existingErrors = new ArrayList<>();
        List<NoticePushLogDO> pushLogs = new ArrayList<>();
        NoticePushContext context = buildContext(announcement, user, receipt.getUserId());

        for (String code : configuredChannels) {
            NoticeChannel channel = safeChannel(code);
            if (channel == null) {
                continue;
            }
            if (!subscriptionService.isChannelAllowed(receipt.getUserId(), announcement.getCategory(), channel)) {
                continue;
            }
            NoticeChannelResult previous = detail.get(code);
            if (previous != null && previous.isSuccess()) {
                continue;
            }
            NoticeChannelResult result = trySend(senders, channel, context);
            detail.put(code, result);
            pushLogs.add(buildPushLog(announcement.getId(), receipt.getId(), receipt.getUserId(), code, attempt, result));
        }
        detail.values().stream().filter(r -> !r.isSuccess()).forEach(existingErrors::add);
        applyReceiptResult(receipt, attempt, detail, existingErrors.stream()
                .map(r -> r.getError()).collect(Collectors.toList()));
        receiptMapper.updateById(receipt);
        savePushLogs(pushLogs);
        return true;
    }

    private NoticeChannelResult trySend(Map<String, NoticeChannelSender> senders, NoticeChannel channel, NoticePushContext context) {
        NoticeChannelSender sender = senders.get(channel.getCode());
        if (sender == null) {
            return NoticeChannelResult.fail("未找到渠道发送器: " + channel.getCode());
        }
        try {
            sender.send(context);
            return NoticeChannelResult.ok();
        } catch (Exception e) {
            log.warn("公告推送失败, announcementId={}, userId={}, channel={}, error={}",
                    context.getAnnouncementId(), context.getUserId(), channel.getCode(), e.getMessage());
            String message = e.getMessage() == null || e.getMessage().isEmpty()
                    ? e.getClass().getSimpleName() : e.getMessage();
            return NoticeChannelResult.fail(message);
        }
    }

    private void applyReceiptResult(NoticeReceiptDO receipt, int attempt,
                                    Map<String, NoticeChannelResult> detail, List<String> errors) {
        receipt.setRetryCount(attempt);
        receipt.setDeliveryDetail(NoticeJsonUtils.toJson(detail));
        receipt.setUpdateTime(new Date());
        if (detail.isEmpty()) {
            receipt.setPushStatus(PushStatus.SKIPPED.getCode());
            receipt.setLastError(null);
            receipt.setNextRetryTime(null);
        } else if (errors.isEmpty()) {
            receipt.setPushStatus(PushStatus.SUCCESS.getCode());
            receipt.setLastError(null);
            receipt.setNextRetryTime(null);
        } else if (attempt >= maxAttempts) {
            receipt.setPushStatus(PushStatus.EXHAUSTED.getCode());
            receipt.setLastError(truncate(NoticeAssembler.joinErrors(errors)));
            receipt.setNextRetryTime(null);
        } else {
            receipt.setPushStatus(PushStatus.FAILED.getCode());
            receipt.setLastError(truncate(NoticeAssembler.joinErrors(errors)));
            receipt.setNextRetryTime(calculateNextRetry(attempt));
        }
    }

    private void markStopped(NoticeReceiptDO receipt, String reason) {
        receipt.setPushStatus(PushStatus.EXHAUSTED.getCode());
        receipt.setLastError(reason);
        receipt.setNextRetryTime(null);
        receipt.setUpdateTime(new Date());
    }

    private NoticePushContext buildContext(NoticeAnnouncementDO announcement, NoticeUserDTO user, Long userId) {
        NoticePushContext context = new NoticePushContext();
        context.setAnnouncementId(announcement.getId());
        context.setTitle(announcement.getTitle());
        context.setContent(announcement.getContent());
        context.setCategory(announcement.getCategory());
        context.setPriority(announcement.getPriority());
        context.setPublishTime(announcement.getPublishTime());
        context.setUserId(userId);
        if (user != null) {
            context.setUsername(user.getUsername());
            context.setNickname(user.getNickname());
            context.setEmail(user.getEmail());
            context.setMobile(user.getMobile());
        }
        return context;
    }

    private NoticePushLogDO buildPushLog(Long announcementId, Long receiptId, Long userId,
                                         String channel, int attempt, NoticeChannelResult result) {
        NoticePushLogDO logDO = new NoticePushLogDO();
        logDO.setId(IdUtils.getSnowflakeId());
        logDO.setAnnouncementId(announcementId);
        logDO.setReceiptId(receiptId);
        logDO.setUserId(userId);
        logDO.setChannel(channel);
        logDO.setAttempt(attempt);
        logDO.setSuccess(result.isSuccess());
        logDO.setError(truncate(result.getError()));
        return logDO;
    }

    private Map<String, NoticeChannelSender> senderMap() {
        Map<String, NoticeChannelSender> map = new HashMap<>();
        if (channelSenders != null) {
            for (NoticeChannelSender sender : channelSenders) {
                map.put(sender.channel().getCode(), sender);
            }
        }
        return map;
    }

    private Map<Long, NoticeUserDTO> activeUserMap() {
        List<NoticeUserDTO> users = targetResolver.fetchActiveUsers();
        Map<Long, NoticeUserDTO> map = new HashMap<>();
        for (NoticeUserDTO user : users) {
            map.put(user.getId(), user);
        }
        return map;
    }

    private NoticeChannel safeChannel(String code) {
        try {
            return NoticeChannel.valueOf(code);
        } catch (Exception e) {
            return null;
        }
    }

    /** 指数退避：base * 2^(attempt-1)，上限 maxRetryIntervalSeconds */
    Date calculateNextRetry(int attempt) {
        long delay = Math.max(1L, baseRetrySeconds);
        long maxDelay = Math.max(delay, maxRetryIntervalSeconds);
        for (int i = 1; i < attempt; i++) {
            delay = Math.min(delay * 2, maxDelay);
        }
        return new Date(System.currentTimeMillis() + delay * 1000L);
    }

    private String truncate(String message) {
        if (message == null) {
            return null;
        }
        return message.length() > 500 ? message.substring(0, 500) : message;
    }

    private void saveReceipts(List<NoticeReceiptDO> receipts) {
        for (int i = 0; i < receipts.size(); i += DB_BATCH_SIZE) {
            List<NoticeReceiptDO> batch = receipts.subList(i, Math.min(i + DB_BATCH_SIZE, receipts.size()));
            batch.forEach(receiptMapper::updateById);
        }
    }

    private void savePushLogs(List<NoticePushLogDO> pushLogs) {
        for (int i = 0; i < pushLogs.size(); i += DB_BATCH_SIZE) {
            List<NoticePushLogDO> batch = pushLogs.subList(i, Math.min(i + DB_BATCH_SIZE, pushLogs.size()));
            batch.forEach(pushLogMapper::insert);
        }
    }
}
