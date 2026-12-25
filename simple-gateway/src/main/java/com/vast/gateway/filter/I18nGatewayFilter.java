package com.vast.gateway.filter;

import com.vast.common.constant.HeaderConstants;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.regex.Pattern;

/**
 * 国际化过滤器：从请求参数或 Accept-Language 头提取语言标签并透传下游。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Component
public class I18nGatewayFilter implements GlobalFilter, Ordered {

    private static final Pattern LANGUAGE_TAG_PATTERN = Pattern.compile("^[a-zA-Z]{2,3}(-[a-zA-Z0-9]{2,8})*$");
    private static final String LANGUAGE_SEPARATOR = ",";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String lang = exchange.getRequest().getQueryParams().getFirst(HeaderConstants.LANG_PARAM);
        if (!StringUtils.hasText(lang)) {
            String acceptLanguage = exchange.getRequest().getHeaders().getFirst(HeaderConstants.ACCEPT_LANGUAGE);
            if (StringUtils.hasText(acceptLanguage)) {
                lang = acceptLanguage.split(LANGUAGE_SEPARATOR)[0].trim();
            }
        }
        if (StringUtils.hasText(lang) && LANGUAGE_TAG_PATTERN.matcher(lang).matches()) {
            ServerHttpRequest request = exchange.getRequest().mutate()
                    .header(HeaderConstants.LANG, lang)
                    .build();
            exchange = exchange.mutate().request(request).build();
        }
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
