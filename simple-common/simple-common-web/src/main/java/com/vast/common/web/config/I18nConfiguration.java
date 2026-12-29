package com.vast.common.web.config;

import com.vast.common.constant.HeaderConstants;
import com.vast.common.util.LocaleUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.servlet.LocaleResolver;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Locale;

/**
 * 国际化配置：按 {@code lang} 参数 &gt; {@code X-Lang} 请求头 &gt; {@code Accept-Language} 请求头
 * 的顺序协商语言，默认简体中文，并在响应中返回 {@code Content-Language}。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Configuration
public class I18nConfiguration {

    private static final String LOCALE_ATTRIBUTE = I18nConfiguration.class.getName() + ".LOCALE";

    /**
     * 创建基于请求的语言解析器。
     *
     * @return 语言解析器
     */
    @Bean
    public LocaleResolver localeResolver() {
        return new LocaleResolver() {
            @Override
            public Locale resolveLocale(HttpServletRequest request) {
                Object attribute = request.getAttribute(LOCALE_ATTRIBUTE);
                if (attribute instanceof Locale) {
                    return (Locale) attribute;
                }
                Locale locale = LocaleUtils.resolve(
                        request.getParameter(HeaderConstants.LANG_PARAM),
                        request.getHeader(HeaderConstants.LANG),
                        request.getHeader(HeaderConstants.ACCEPT_LANGUAGE));
                request.setAttribute(LOCALE_ATTRIBUTE, locale);
                return locale;
            }

            @Override
            public void setLocale(HttpServletRequest request, HttpServletResponse response, Locale locale) {
                if (locale == null) {
                    return;
                }
                Locale normalized = LocaleUtils.parseLanguageTag(locale.toLanguageTag());
                Locale target = normalized == null ? LocaleUtils.DEFAULT_LOCALE : normalized;
                request.setAttribute(LOCALE_ATTRIBUTE, target);
                if (response != null) {
                    response.setHeader(HttpHeaders.CONTENT_LANGUAGE, LocaleUtils.toHeaderValue(target));
                }
            }
        };
    }

}
