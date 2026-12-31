package com.vast.notice.push;

import com.vast.notice.enums.NoticeChannel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/**
 * 邮件推送渠道：需在 application.yml 中配置 notice.push.email.enabled=true 与 spring.mail.*。
 */
@Component
public class EmailNoticeChannelSender implements NoticeChannelSender {

    @Autowired(required = false)
    private JavaMailSender javaMailSender;

    @Value("${notice.push.email.enabled:false}")
    private boolean enabled;

    @Value("${notice.push.email.from:}")
    private String from;

    @Override
    public NoticeChannel channel() {
        return NoticeChannel.EMAIL;
    }

    @Override
    public void send(NoticePushContext context) throws Exception {
        if (!enabled) {
            throw new IllegalStateException("邮件推送未启用");
        }
        if (javaMailSender == null) {
            throw new IllegalStateException("邮件服务未配置 spring.mail");
        }
        if (context.getEmail() == null || context.getEmail().trim().isEmpty()) {
            throw new IllegalStateException("用户未配置邮箱");
        }
        SimpleMailMessage message = new SimpleMailMessage();
        if (from != null && !from.trim().isEmpty()) {
            message.setFrom(from);
        }
        message.setTo(context.getEmail());
        String prefix = context.getSubjectPrefix() == null ? "" : context.getSubjectPrefix();
        message.setSubject(prefix + context.getTitle());
        message.setText(context.getContent() == null ? "" : context.getContent());
        javaMailSender.send(message);
    }
}
