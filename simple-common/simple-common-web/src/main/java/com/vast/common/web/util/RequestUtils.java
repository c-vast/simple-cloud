package com.vast.common.web.util;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

/**
 * 请求上下文工具类。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
public final class RequestUtils {

    private RequestUtils() {
    }

    /**
     * 获取当前线程绑定的 HTTP 请求。
     *
     * @return 当前 HTTP 请求
     * @throws IllegalStateException 当前不在 Web 请求上下文中时抛出
     */
    public static HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new IllegalStateException("当前不在 Web 请求上下文中");
        }
        return attributes.getRequest();
    }
}
