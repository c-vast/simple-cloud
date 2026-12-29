package com.vast.common.web.config;

import com.vast.common.constant.HeaderConstants;
import com.vast.common.util.LocaleUtils;
import com.vast.common.web.interceptor.LogInterceptor;
import com.vast.common.web.interceptor.UserAuthInterceptor;
import com.vast.common.web.util.I18nUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Copyright (C), 2020-2026, c-vast工作室
 *
 * @FileName: WebMvcConfiguration
 * @Author: hechenghao1998@foxmail.com
 * @Date: 2026/3/13 17:19
 * @Description:
 * @since 1.0.0
 */
@Configuration
public class WebMvcConfiguration implements WebMvcConfigurer {

    @Autowired
    private LogInterceptor logInterceptor;

    @Autowired
    private UserAuthInterceptor userAuthInterceptor;

    /**
     * 创建语言切换拦截器。
     *
     * @return 语言切换拦截器
     */
    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName(HeaderConstants.LANG_PARAM);
        return interceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(logInterceptor);
        registry.addInterceptor(userAuthInterceptor);
        registry.addInterceptor(localeChangeInterceptor());
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
                response.setHeader(HttpHeaders.CONTENT_LANGUAGE, LocaleUtils.toHeaderValue(I18nUtils.getLocale()));
                return true;
            }
        });
    }
}
