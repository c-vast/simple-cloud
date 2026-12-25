package com.vast.auth.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI 文档配置。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Configuration
public class OpenApiConfiguration {

    /**
     * 自定义鉴权服务 OpenAPI 元信息。
     *
     * @return OpenAPI 实例
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("鉴权服务 API")
                        .version("1.0.0")
                        .description("鉴权服务接口文档"));
    }
}
