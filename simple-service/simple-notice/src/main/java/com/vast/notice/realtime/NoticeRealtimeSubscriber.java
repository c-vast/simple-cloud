package com.vast.notice.realtime;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vast.notice.dto.NoticeRealtimeEventDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

/**
 * 订阅 Redis Pub/Sub 广播，将其转换为本机 Spring 事件供 SSE 连接消费。
 */
@Slf4j
@Component
public class NoticeRealtimeSubscriber implements MessageListener {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;

    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            NoticeRealtimeEventDTO event = objectMapper.readValue(message.getBody(), NoticeRealtimeEventDTO.class);
            applicationEventPublisher.publishEvent(event);
        } catch (Exception e) {
            log.error("解析公告即时推送事件失败", e);
        }
    }
}
