package com.vast.common.web.config;

import com.vast.common.constant.HeaderConstants;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.LocaleResolver;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Locale;

/**
 * 国际化配置：从请求头解析客户端语言偏好，默认使用简体中文。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Configuration
public class I18nConfiguration {
    /**
     * 创建基于请求头的语言解析器。
     *
     * @return 语言解析器
     */
    @Bean
    public LocaleResolver localeResolver() {
        return new LocaleResolver() {
            @Override
            public Locale resolveLocale(HttpServletRequest request) {
                String lang = request.getHeader(HeaderConstants.LANG);
                if (StringUtils.hasText(lang)) {
                    return Locale.forLanguageTag(lang.replace('_', '-'));
                }
                return Locale.SIMPLIFIED_CHINESE;
            }

            @Override
            public void setLocale(HttpServletRequest request, HttpServletResponse response, Locale locale) {
            }
        };
    }
}
