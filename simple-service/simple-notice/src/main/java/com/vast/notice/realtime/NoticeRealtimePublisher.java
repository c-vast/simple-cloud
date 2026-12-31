package com.vast.notice.realtime;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vast.notice.dto.NoticeRealtimeEventDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * 即时推送事件发布器：优先经 Redis Pub/Sub 跨实例广播，Redis 不可用时降级为本机事件。
 */
@Slf4j
@Component
public class NoticeRealtimePublisher {

    public static final String TOPIC = "simple:notice:realtime";

    @Autowired(required = false)
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;

    public void publish(NoticeRealtimeEventDTO event) {
        if (event == null) {
            return;
        }
        try {
            if (stringRedisTemplate == null) {
                throw new IllegalStateException("StringRedisTemplate 不可用");
            }
            String payload = objectMapper.writeValueAsString(event);
            stringRedisTemplate.convertAndSend(TOPIC, payload);
        } catch (Exception e) {
            log.warn("Redis 即时推送不可用，降级为本机事件广播, announcementId={}", event.getAnnouncementId(), e);
            applicationEventPublisher.publishEvent(event);
        }
    }
}
