package com.vast.notice.push;

import com.vast.notice.enums.NoticeChannel;

/**
 * 公告推送渠道发送器，新增渠道只需实现此接口并注册为 Spring Bean。
 */
public interface NoticeChannelSender {

    NoticeChannel channel();

    /**
     * 发送公告；失败时抛出异常，由推送服务记录日志并安排重试。
     */
    void send(NoticePushContext context) throws Exception;
}
