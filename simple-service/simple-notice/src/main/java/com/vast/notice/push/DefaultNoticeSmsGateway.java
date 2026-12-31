package com.vast.notice.push;

import lombok.extern.slf4j.Slf4j;

/**
 * 默认短信网关实现：仅记录日志，用于本地联调；
 * 由 {@link NoticePushConfiguration} 在缺少自定义 {@link NoticeSmsGateway} Bean 时注册。
 */
@Slf4j
public class DefaultNoticeSmsGateway implements NoticeSmsGateway {

    @Override
    public void send(String mobile, String content) {
        log.info("[SMS] mobile={}, content={}", mobile, content);
    }
}
