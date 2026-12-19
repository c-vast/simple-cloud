package com.vast.gateway.handler;

import com.vast.gateway.result.Result;
import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.boot.autoconfigure.web.reactive.error.AbstractErrorWebExceptionHandler;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.reactive.error.ErrorAttributes;
import org.springframework.context.ApplicationContext;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerCodecConfigurer;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.RequestPredicates;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * 网关全局错误处理器，将 WebFlux 错误响应（如 503/404）包装为统一的 Result 格式。
 *
 * <p>通过 {@code @Order(-2)} 覆盖 Spring Boot 默认的 DefaultErrorWebExceptionHandler（order=-1）。
 */
@Component
@Order(-2)
public class JsonErrorWebExceptionHandler extends AbstractErrorWebExceptionHandler {

    private static final int CODE_REMOTE_CALL_FAILED = 3001;
    private static final int CODE_PARAM_ERROR = 1006;
    private static final int CODE_SYSTEM_ERROR = 10000;

    public JsonErrorWebExceptionHandler(ErrorAttributes errorAttributes,
                                        WebProperties webProperties,
                                        ApplicationContext applicationContext,
                                        ServerCodecConfigurer serverCodecConfigurer) {
        super(errorAttributes, webProperties.getResources(), applicationContext);
        setMessageWriters(serverCodecConfigurer.getWriters());
        setMessageReaders(serverCodecConfigurer.getReaders());
    }

    @Override
    protected RouterFunction<ServerResponse> getRoutingFunction(ErrorAttributes errorAttributes) {
        return RouterFunctions.route(RequestPredicates.all(), this::renderErrorResponse);
    }

    private Mono<ServerResponse> renderErrorResponse(ServerRequest request) {
        Map<String, Object> attributes = getErrorAttributes(request, ErrorAttributeOptions.of());
        int httpStatus = extractStatus(attributes);
        Result<Void> result = Result.failure(mapCode(httpStatus), mapMessage(httpStatus));
        return ServerResponse.status(httpStatus)
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(result));
    }

    private int extractStatus(Map<String, Object> attributes) {
        Object status = attributes.get("status");
        if (status instanceof Number) {
            return ((Number) status).intValue();
        }
        return HttpStatus.INTERNAL_SERVER_ERROR.value();
    }

    private int mapCode(int httpStatus) {
        if (httpStatus == HttpStatus.SERVICE_UNAVAILABLE.value()) {
            return CODE_REMOTE_CALL_FAILED;
        }
        if (httpStatus >= 400 && httpStatus < 500) {
            return CODE_PARAM_ERROR;
        }
        return CODE_SYSTEM_ERROR;
    }

    private String mapMessage(int httpStatus) {
        if (httpStatus == HttpStatus.SERVICE_UNAVAILABLE.value()) {
            return "服务暂不可用，请稍后重试";
        }
        if (httpStatus == HttpStatus.NOT_FOUND.value()) {
            return "请求的资源不存在";
        }
        if (httpStatus >= 400 && httpStatus < 500) {
            return "请求参数或路径错误";
        }
        return "系统异常，请稍后重试";
    }
}
