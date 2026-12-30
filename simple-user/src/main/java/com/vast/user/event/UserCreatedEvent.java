package com.vast.user.event;

import com.vast.user.vo.RegistrationMessageVO;

import java.util.Locale;

/**
 * 用户创建成功事件，在事务提交后触发注册成功通知。
 */
public class UserCreatedEvent {

    private final RegistrationMessageVO message;
    private final Locale locale;

    public UserCreatedEvent(RegistrationMessageVO message, Locale locale) {
        this.message = message;
        this.locale = locale;
    }

    public RegistrationMessageVO getMessage() {
        return message;
    }

    public Locale getLocale() {
        return locale;
    }
}
