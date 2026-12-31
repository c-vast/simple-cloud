package com.vast.notice.realtime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

/**
 * 公告即时推送 Redis Pub/Sub 监听容器配置。
 */
@Configuration
public class NoticeRedisPubSubConfiguration {

    @Autowired
    private NoticeRealtimeSubscriber subscriber;

    @Bean
    public RedisMessageListenerContainer noticeRedisMessageListenerContainer(RedisConnectionFactory connectionFactory) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(subscriber, new ChannelTopic(NoticeRealtimePublisher.TOPIC));
        return container;
    }
}
