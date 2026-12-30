package com.vast.notice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("通知公告服务 API")
                        .version("1.0.0")
                        .description("通知公告创建、发布、即时推送与订阅偏好管理接口"));
    }
}
