package com.vast.notice.push;

import com.vast.notice.dto.NoticeRealtimeEventDTO;
import com.vast.notice.enums.NoticeChannel;
import com.vast.notice.realtime.NoticeRealtimePublisher;
import com.vast.notice.util.NoticeJsonUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 站内消息渠道：公告送达记录已落库，此处向在线用户即时推送事件。
 */
@Component
public class InAppNoticeChannelSender implements NoticeChannelSender {

    private static final int SUMMARY_MAX_LENGTH = 120;

    @Autowired
    private NoticeRealtimePublisher realtimePublisher;

    @Override
    public NoticeChannel channel() {
        return NoticeChannel.IN_APP;
    }

    @Override
    public void send(NoticePushContext context) {
        NoticeRealtimeEventDTO event = new NoticeRealtimeEventDTO();
        event.setEventType(NoticeRealtimeEventDTO.TYPE_PUSH);
        event.setAnnouncementId(context.getAnnouncementId());
        event.setUserId(context.getUserId());
        event.setTitle(context.getTitle());
        event.setSummary(NoticeJsonUtils.summarize(context.getContent(), SUMMARY_MAX_LENGTH));
        event.setCategory(context.getCategory());
        event.setPriority(context.getPriority());
        event.setPublishTime(context.getPublishTime());
        event.setTimestamp(new java.util.Date());
        realtimePublisher.publish(event);
    }
}
