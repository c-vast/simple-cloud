package com.vast.common.web.util;

import com.vast.common.util.LocaleUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContext;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * 国际化消息工具类。
 *
 * <p>Spring 容器启动时注入配置的 {@link MessageSource}；在脱离 Spring 容器的单元测试中，
 * 自动回退到基于 classpath {@code i18n/messages} 的 UTF-8 消息源，保证消息解析行为一致。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Component
public final class I18nUtils {

    private static volatile MessageSource messageSource;
    private static final MessageSource FALLBACK_MESSAGE_SOURCE = createFallbackMessageSource();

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
     * @return 国际化消息，消息码不存在时返回消息码本身
     */
    public static String msg(String code, Object... args) {
        return msg(code, getLocale(), args);
    }

    /**
     * 使用指定语言环境获取国际化消息。
     *
     * @param code   消息码
     * @param locale 语言环境
     * @param args   消息参数
     * @return 国际化消息，消息码不存在时返回消息码本身
     */
    public static String msg(String code, Locale locale, Object... args) {
        Locale target = locale == null ? LocaleUtils.DEFAULT_LOCALE : locale;
        MessageSource source = messageSource == null ? FALLBACK_MESSAGE_SOURCE : messageSource;
        return source.getMessage(code, args, code, target);
    }

    /**
     * 获取当前线程语言环境；未绑定请求语言上下文时返回默认简体中文，
     * 避免受 JVM 默认语言影响导致行为不确定。
     *
     * @return 当前 Locale
     */
    public static Locale getLocale() {
        LocaleContext context = LocaleContextHolder.getLocaleContext();
        if (context == null || context.getLocale() == null) {
            return LocaleUtils.DEFAULT_LOCALE;
        }
        return context.getLocale();
    }

    private static MessageSource createFallbackMessageSource() {
        ResourceBundleMessageSource source = new ResourceBundleMessageSource();
        source.setBasename("i18n/messages");
        source.setDefaultEncoding(StandardCharsets.UTF_8.name());
        source.setFallbackToSystemLocale(false);
        return source;
    }
}
