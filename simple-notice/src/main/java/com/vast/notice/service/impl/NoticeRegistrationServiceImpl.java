package com.vast.notice.service.impl;

import com.vast.common.web.util.I18nUtils;
import com.vast.notice.enums.NoticeChannel;
import com.vast.notice.push.NoticeChannelSender;
import com.vast.notice.push.NoticePushContext;
import com.vast.notice.service.NoticeRegistrationService;
import com.vast.notice.vo.RegistrationMessageVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 注册成功消息推送实现。
 *
 * <p>按「邮件优先、短信兜底」选择已启用且具备联系方式的渠道；注册通知属于事务型消息，
 * 不受公告订阅偏好过滤，任何渠道异常均被吞掉并记录日志，避免影响用户创建结果。
 */
@Slf4j
@Service
public class NoticeRegistrationServiceImpl implements NoticeRegistrationService {

    @Autowired
    private List<NoticeChannelSender> channelSenders;

    @Value("${notice.registration.enabled:true}")
    private boolean enabled;

    @Value("${notice.push.email.enabled:false}")
    private boolean emailEnabled;

    @Value("${notice.push.sms.enabled:false}")
    private boolean smsEnabled;

    @Override
    public void sendRegistrationMessage(RegistrationMessageVO message) {
        if (!enabled) {
            log.debug("注册成功通知已关闭, username={}", message == null ? null : message.getUsername());
            return;
        }
        if (message == null || !StringUtils.hasText(message.getUsername())) {
            log.warn("注册成功通知缺少用户名，跳过推送");
            return;
        }

        List<NoticeChannel> candidates = new ArrayList<>(2);
        if (emailEnabled && StringUtils.hasText(message.getEmail())) {
            candidates.add(NoticeChannel.EMAIL);
        }
        if (smsEnabled && StringUtils.hasText(message.getMobile())) {
            candidates.add(NoticeChannel.SMS);
        }
        if (candidates.isEmpty()) {
            log.info("注册成功通知无可用渠道（未开启邮件/短信或用户无联系方式）, userId={}, username={}",
                    message.getUserId(), message.getUsername());
            return;
        }

        NoticePushContext context = buildContext(message);
        Map<String, NoticeChannelSender> senders = senderMap();
        for (NoticeChannel channel : candidates) {
            NoticeChannelSender sender = senders.get(channel.getCode());
            if (sender == null) {
                log.warn("注册成功通知未找到渠道发送器, channel={}, username={}",
                        channel.getCode(), message.getUsername());
                continue;
            }
            try {
                sender.send(context);
                log.info("注册成功通知发送成功, userId={}, username={}, channel={}",
                        message.getUserId(), message.getUsername(), channel.getCode());
                return;
            } catch (Exception e) {
                log.warn("注册成功通知发送失败, userId={}, username={}, channel={}, error={}",
                        message.getUserId(), message.getUsername(), channel.getCode(), e.getMessage());
            }
        }
        log.warn("注册成功通知所有候选渠道均失败, userId={}, username={}",
                message.getUserId(), message.getUsername());
    }

    private NoticePushContext buildContext(RegistrationMessageVO message) {
        String displayName = StringUtils.hasText(message.getNickname())
                ? message.getNickname() : message.getUsername();
        NoticePushContext context = new NoticePushContext();
        context.setSubjectPrefix("");
        context.setTitle(I18nUtils.msg("notice.registration.subject"));
        context.setContent(I18nUtils.msg("notice.registration.content", displayName));
        context.setUserId(message.getUserId());
        context.setUsername(message.getUsername());
        context.setNickname(message.getNickname());
        context.setEmail(message.getEmail());
        context.setMobile(message.getMobile());
        return context;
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
}
