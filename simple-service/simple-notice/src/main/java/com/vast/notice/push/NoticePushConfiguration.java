package com.vast.notice.push;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 推送渠道默认 Bean 配置：未注册自定义短信网关时提供日志实现。
 */
@Configuration
public class NoticePushConfiguration {

    @Bean
    @ConditionalOnMissingBean(NoticeSmsGateway.class)
    public NoticeSmsGateway defaultNoticeSmsGateway() {
        return new DefaultNoticeSmsGateway();
    }
}
