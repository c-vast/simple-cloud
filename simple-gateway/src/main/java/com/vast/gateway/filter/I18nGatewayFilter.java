package com.vast.gateway.filter;

import com.vast.common.constant.HeaderConstants;
import com.vast.common.util.LocaleUtils;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Locale;

/**
 * 国际化过滤器：按 {@code lang} 参数 &gt; {@code X-Lang} 请求头 &gt; {@code Accept-Language}
 * 的顺序协商语言，通过 {@code X-Lang} 透传下游，并回写 {@code Content-Language}。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Component
public class I18nGatewayFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        Locale locale = LocaleUtils.resolve(
                exchange.getRequest().getQueryParams().getFirst(HeaderConstants.LANG_PARAM),
                exchange.getRequest().getHeaders().getFirst(HeaderConstants.LANG),
                exchange.getRequest().getHeaders().getFirst(HeaderConstants.ACCEPT_LANGUAGE));
        String lang = LocaleUtils.toHeaderValue(locale);
        ServerHttpRequest request = exchange.getRequest().mutate()
                .header(HeaderConstants.LANG, lang)
                .build();
        exchange = exchange.mutate().request(request).build();
        exchange.getResponse().getHeaders().set(HttpHeaders.CONTENT_LANGUAGE, lang);
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
