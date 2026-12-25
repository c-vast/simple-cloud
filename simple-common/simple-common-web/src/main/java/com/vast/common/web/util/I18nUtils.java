package com.vast.common.web.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * 国际化消息工具类。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Component
public final class I18nUtils {
    private static MessageSource messageSource;

    private I18nUtils() {
    }

    /**
     * 注入消息源。
     *
     * @param messageSource 消息源
     */
    @Autowired
    public void setMessageSource(MessageSource messageSource) {
        I18nUtils.messageSource = messageSource;
    }

    /**
     * 使用当前线程的语言环境获取国际化消息。
     *
     * @param code 消息码
     * @param args 消息参数
     * @return 国际化消息
     */
    public static String msg(String code, Object... args) {
        return messageSource.getMessage(code, args, LocaleContextHolder.getLocale());
    }

    /**
     * 使用指定语言环境获取国际化消息。
     *
     * @param code   消息码
     * @param locale 语言环境
     * @param args   消息参数
     * @return 国际化消息
     */
    public static String msg(String code, Locale locale, Object... args) {
        return messageSource.getMessage(code, args, locale);
    }
}
