package com.vast.common.web.interceptor;

import cn.hutool.core.util.StrUtil;
import com.vast.common.constant.HeaderConstants;
import com.vast.common.web.context.BaseContextHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Copyright (C), 2020-2026, c-vast工作室
 *
 * @FileName: UserAuthInterceptor
 * @Author: hechenghao1998@foxmail.com
 * @Date: 2026/9/26 16:12
 * @Description:
 * @since 1.0.0
 */
@Slf4j
@Component
public class UserAuthInterceptor implements HandlerInterceptor {


    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String userId = request.getHeader(HeaderConstants.USER_ID);
        String username = request.getHeader(HeaderConstants.USERNAME);
        if (!StrUtil.isEmpty(userId)) {
            BaseContextHandler.set(BaseContextHandler.KEY_CURRENT_USER_ID, userId);
        }
        if (!StrUtil.isEmpty(username)) {
            BaseContextHandler.set(BaseContextHandler.KEY_CURRENT_USER, username);
        }
        return HandlerInterceptor.super.preHandle(request, response, handler);
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        BaseContextHandler.remove();
        HandlerInterceptor.super.afterCompletion(request, response, handler, ex);
    }
}
