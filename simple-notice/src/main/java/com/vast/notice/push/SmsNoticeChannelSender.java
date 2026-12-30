package com.vast.notice.push;

import com.vast.notice.enums.NoticeChannel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 短信推送渠道：需在 application.yml 中配置 notice.push.sms.enabled=true；
 * 默认使用 {@link DefaultNoticeSmsGateway}，可注册自定义 {@link NoticeSmsGateway} Bean 覆盖。
 */
@Component
public class SmsNoticeChannelSender implements NoticeChannelSender {

    @Autowired
    private NoticeSmsGateway smsGateway;

    @Value("${notice.push.sms.enabled:false}")
    private boolean enabled;

    @Override
    public NoticeChannel channel() {
        return NoticeChannel.SMS;
    }

    @Override
    public void send(NoticePushContext context) throws Exception {
        if (!enabled) {
            throw new IllegalStateException("短信推送未启用");
        }
        if (context.getMobile() == null || context.getMobile().trim().isEmpty()) {
            throw new IllegalStateException("用户未配置手机号");
        }
        smsGateway.send(context.getMobile(), context.getTitle() + "：" + context.getContent());
    }
}
