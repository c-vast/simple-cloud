package com.vast.common.web.feign;

import com.vast.common.constant.HeaderConstants;
import com.vast.common.util.LocaleUtils;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * 为所有 Feign 内部调用打上标记头（跳过重复审计），并透传当前请求语言偏好，
 * 使跨服务调用返回的异常/提示消息与客户端语言一致。
 */
@Component
public class InternalCallFeignInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {
        template.header(HeaderConstants.INTERNAL_CALL, "true");
        if (LocaleContextHolder.getLocaleContext() != null
                && !template.headers().containsKey(HeaderConstants.LANG)) {
            Locale locale = LocaleContextHolder.getLocale();
            template.header(HeaderConstants.LANG, LocaleUtils.toHeaderValue(locale));
        }
    }
}
