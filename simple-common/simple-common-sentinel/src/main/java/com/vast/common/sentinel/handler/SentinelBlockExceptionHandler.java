package com.vast.common.sentinel.handler;

import com.alibaba.csp.sentinel.adapter.spring.webmvc.callback.BlockExceptionHandler;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;

/**
 * Sentinel 限流/降级统一响应处理器。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Component
public class SentinelBlockExceptionHandler implements BlockExceptionHandler {

    private static final int STATUS_TOO_MANY_REQUESTS = HttpStatus.TOO_MANY_REQUESTS.value();
    private static final String CONTENT_TYPE = MediaType.APPLICATION_JSON_VALUE + ";charset=" + StandardCharsets.UTF_8.name();
    private static final String BLOCK_RESPONSE = "{\"success\":false,\"code\":" + STATUS_TOO_MANY_REQUESTS
            + ",\"message\":\"请求过于频繁，请稍后重试\"}";

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, BlockException e) throws Exception {
        response.setStatus(STATUS_TOO_MANY_REQUESTS);
        response.setContentType(CONTENT_TYPE);
        response.getWriter().write(BLOCK_RESPONSE);
    }
}
