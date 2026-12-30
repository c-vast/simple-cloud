package com.vast.user.listener;

import com.vast.common.web.result.Result;
import com.vast.user.event.UserCreatedEvent;
import com.vast.user.feign.NoticeFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContext;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 用户创建成功后异步推送注册通知；通知失败只记录日志，不影响用户添加/注册结果。
 */
@Slf4j
@Component
public class UserRegistrationNoticeListener {

    @Autowired
    private NoticeFeignClient noticeFeignClient;

    @Async("userNoticeExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onUserCreated(UserCreatedEvent event) {
        LocaleContext previous = LocaleContextHolder.getLocaleContext();
        try {
            LocaleContextHolder.setLocale(event.getLocale() == null ? null : event.getLocale());
            Result<Void> result = noticeFeignClient.sendRegistrationMessage(event.getMessage());
            if (result == null || !Boolean.TRUE.equals(result.getSuccess())) {
                log.warn("注册成功通知推送失败, userId={}, username={}, message={}",
                        event.getMessage().getUserId(), event.getMessage().getUsername(),
                        result == null ? "空响应" : result.getMessage());
            }
        } catch (Exception e) {
            log.warn("注册成功通知推送异常, userId={}, username={}, error={}",
                    event.getMessage().getUserId(), event.getMessage().getUsername(), e.getMessage());
        } finally {
            LocaleContextHolder.setLocaleContext(previous);
        }
    }
}
