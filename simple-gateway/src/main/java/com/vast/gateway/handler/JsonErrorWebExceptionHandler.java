package com.vast.gateway.handler;

import com.vast.common.constant.HeaderConstants;
import com.vast.common.util.LocaleUtils;
import com.vast.gateway.result.Result;
import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.boot.autoconfigure.web.reactive.error.AbstractErrorWebExceptionHandler;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.reactive.error.ErrorAttributes;
import org.springframework.context.ApplicationContext;
import org.springframework.context.MessageSource;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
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

import java.util.Locale;
import java.util.Map;

/**
 * 网关全局错误处理器，将 WebFlux 错误响应（如 503/404）包装为统一的 Result 格式，
 * 并按客户端语言偏好返回国际化错误消息。
 *
 * <p>通过 {@code @Order(-2)} 覆盖 Spring Boot 默认的 DefaultErrorWebExceptionHandler（order=-1）。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Component
@Order(JsonErrorWebExceptionHandler.ERROR_HANDLER_ORDER)
public class JsonErrorWebExceptionHandler extends AbstractErrorWebExceptionHandler {

    /** 错误处理器排序优先级，需高于 Spring Boot 默认处理器的 -1 */
    public static final int ERROR_HANDLER_ORDER = -2;
    private static final String ATTR_STATUS = "status";
    private static final int STATUS_CLIENT_ERROR_MIN = HttpStatus.BAD_REQUEST.value();
    private static final int STATUS_SERVER_ERROR_MIN = HttpStatus.INTERNAL_SERVER_ERROR.value();
    private static final int CODE_REMOTE_CALL_FAILED = 3001;
    private static final int CODE_PARAM_ERROR = 1006;
    private static final int CODE_SYSTEM_ERROR = 10000;

    private final MessageSource messageSource;

    public JsonErrorWebExceptionHandler(ErrorAttributes errorAttributes,
                                        WebProperties webProperties,
                                        ApplicationContext applicationContext,
                                        ServerCodecConfigurer serverCodecConfigurer,
                                        MessageSource messageSource) {
        super(errorAttributes, webProperties.getResources(), applicationContext);
        setMessageWriters(serverCodecConfigurer.getWriters());
        setMessageReaders(serverCodecConfigurer.getReaders());
        this.messageSource = messageSource;
    }

    @Override
    protected RouterFunction<ServerResponse> getRoutingFunction(ErrorAttributes errorAttributes) {
        return RouterFunctions.route(RequestPredicates.all(), this::renderErrorResponse);
    }

    private Mono<ServerResponse> renderErrorResponse(ServerRequest request) {
        Map<String, Object> attributes = getErrorAttributes(request, ErrorAttributeOptions.of());
        int httpStatus = extractStatus(attributes);
        Locale locale = LocaleUtils.resolve(
                request.queryParams().getFirst(HeaderConstants.LANG_PARAM),
                request.headers().firstHeader(HeaderConstants.LANG),
                request.headers().firstHeader(HeaderConstants.ACCEPT_LANGUAGE));
        String message = messageSource.getMessage(mapMessageKey(httpStatus), null,
                mapDefaultMessage(httpStatus), locale);
        Result<Void> result = Result.failure(mapCode(httpStatus), message);
        return ServerResponse.status(httpStatus)
                .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.CONTENT_LANGUAGE, LocaleUtils.toHeaderValue(locale))
                .body(BodyInserters.fromValue(result));
    }

    private int extractStatus(Map<String, Object> attributes) {
        Object status = attributes.get(ATTR_STATUS);
        if (status instanceof Number) {
            return ((Number) status).intValue();
        }
        return HttpStatus.INTERNAL_SERVER_ERROR.value();
    }

    private int mapCode(int httpStatus) {
        if (httpStatus == HttpStatus.SERVICE_UNAVAILABLE.value()) {
            return CODE_REMOTE_CALL_FAILED;
        }
        if (httpStatus >= STATUS_CLIENT_ERROR_MIN && httpStatus < STATUS_SERVER_ERROR_MIN) {
            return CODE_PARAM_ERROR;
        }
        return CODE_SYSTEM_ERROR;
    }

    private String mapMessageKey(int httpStatus) {
        if (httpStatus == HttpStatus.SERVICE_UNAVAILABLE.value()) {
            return "gateway.error.service.unavailable";
        }
        if (httpStatus == HttpStatus.NOT_FOUND.value()) {
            return "gateway.error.not.found";
        }
        if (httpStatus >= STATUS_CLIENT_ERROR_MIN && httpStatus < STATUS_SERVER_ERROR_MIN) {
            return "gateway.error.bad.request";
        }
        return "gateway.error.system";
    }

    private String mapDefaultMessage(int httpStatus) {
        if (httpStatus == HttpStatus.SERVICE_UNAVAILABLE.value()) {
            return "服务暂不可用，请稍后重试";
        }
        if (httpStatus == HttpStatus.NOT_FOUND.value()) {
            return "请求的资源不存在";
        }
        if (httpStatus >= STATUS_CLIENT_ERROR_MIN && httpStatus < STATUS_SERVER_ERROR_MIN) {
            return "请求参数或路径错误";
        }
        return "系统异常，请稍后重试";
    }
}
