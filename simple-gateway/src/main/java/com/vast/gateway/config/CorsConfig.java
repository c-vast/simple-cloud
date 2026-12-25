package com.vast.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import org.springframework.web.util.pattern.PathPatternParser;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 网关跨域配置，允许的前端来源通过配置项 cors.allowed-origins 指定。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Configuration
public class CorsConfig {

    private static final String ALL_ORIGINS = "*";
    private static final String ALL_PATHS = "/**";
    private static final long CORS_MAX_AGE_SECONDS = 3600L;
    private static final List<String> ALLOWED_METHODS = Collections.unmodifiableList(
            Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "HEAD"));

    @Value("${cors.allowed-origins:*}")
    private List<String> allowedOrigins;

    /**
     * 创建跨域过滤器；仅当来源为明确白名单时才允许携带凭证。
     *
     * @return 跨域过滤器
     */
    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration config = new CorsConfiguration();
        boolean allowAllOrigins = allowedOrigins.contains(ALL_ORIGINS);
        config.setAllowedOriginPatterns(allowAllOrigins ? Collections.singletonList(ALL_ORIGINS) : allowedOrigins);
        config.setAllowedMethods(ALLOWED_METHODS);
        config.setAllowedHeaders(Collections.singletonList(ALL_ORIGINS));
        config.setAllowCredentials(!allowAllOrigins);
        config.setMaxAge(CORS_MAX_AGE_SECONDS);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource(new PathPatternParser());
        source.registerCorsConfiguration(ALL_PATHS, config);
        return new CorsWebFilter(source);
    }
}
