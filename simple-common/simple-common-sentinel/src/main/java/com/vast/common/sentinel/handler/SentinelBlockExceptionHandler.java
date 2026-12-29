package com.vast.common.sentinel.handler;

import com.alibaba.csp.sentinel.adapter.spring.webmvc.callback.BlockExceptionHandler;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Sentinel 限流/降级统一响应处理器，按当前请求语言输出国际化提示。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Component
public class SentinelBlockExceptionHandler implements BlockExceptionHandler {

    private static final int STATUS_TOO_MANY_REQUESTS = HttpStatus.TOO_MANY_REQUESTS.value();
    private static final String CONTENT_TYPE = MediaType.APPLICATION_JSON_VALUE + ";charset=" + StandardCharsets.UTF_8.name();
    private static final String BLOCK_MESSAGE_KEY = "common.sentinel.block";
    private static final String DEFAULT_BLOCK_MESSAGE = "请求过于频繁，请稍后重试";

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, BlockException e) throws Exception {
        Locale locale = LocaleContextHolder.getLocale();
        String message = messageSource.getMessage(BLOCK_MESSAGE_KEY, null, DEFAULT_BLOCK_MESSAGE, locale);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", false);
        body.put("code", STATUS_TOO_MANY_REQUESTS);
        body.put("message", message);
        response.setStatus(STATUS_TOO_MANY_REQUESTS);
        response.setContentType(CONTENT_TYPE);
        response.setHeader(HttpHeaders.CONTENT_LANGUAGE, locale.toLanguageTag());
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
