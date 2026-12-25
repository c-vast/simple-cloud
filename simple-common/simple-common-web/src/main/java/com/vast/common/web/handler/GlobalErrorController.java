package com.vast.common.web.handler;

import com.vast.common.web.enums.ResultCode;
import com.vast.common.web.result.Result;
import com.vast.common.web.result.ResultWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServletRequest;

/**
 * 全局错误控制器，覆盖 Spring Boot 默认的 BasicErrorController。
 *
 * <p>GlobalExceptionHandler 只能捕获进入 DispatcherServlet 的异常，而 404/405 等
 * 在请求匹配阶段就失败的错误不会进入 DispatcherServlet，而是被容器 forward 到
 * /error，由本控制器统一包装为 Result 格式，避免返回 Spring Boot 默认的
 * {timestamp, status, error, path} 结构。
 *
 * <p>实现 ErrorController 接口后，Spring Boot 的 BasicErrorController 会自动退避。
 */
@Slf4j
@RestController
public class GlobalErrorController implements ErrorController {

    private static final int STATUS_NOT_FOUND = HttpStatus.NOT_FOUND.value();
    private static final int STATUS_METHOD_NOT_ALLOWED = HttpStatus.METHOD_NOT_ALLOWED.value();
    private static final int STATUS_CLIENT_ERROR_MIN = HttpStatus.BAD_REQUEST.value();
    private static final int STATUS_SERVER_ERROR_MIN = HttpStatus.INTERNAL_SERVER_ERROR.value();

    @RequestMapping("${server.error.path:${error.path:/error}}")
    public ResponseEntity<Result<Void>> handleError(HttpServletRequest request) {
        Object statusAttr = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        Object uriAttr = request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
        int status = statusAttr instanceof Integer ? (Integer) statusAttr : HttpStatus.INTERNAL_SERVER_ERROR.value();
        String uri = uriAttr == null ? request.getRequestURI() : uriAttr.toString();

        ResultCode resultCode = mapResultCode(status);
        log.warn("请求错误标准化: uri={}, httpStatus={}, code={}", uri, status, resultCode.getCode());
        return ResponseEntity.status(status).body(ResultWrapper.failure(resultCode));
    }

    private ResultCode mapResultCode(int status) {
        if (status == STATUS_NOT_FOUND) {
            return ResultCode.RESOURCE_NOT_FOUND;
        }
        if (status == STATUS_METHOD_NOT_ALLOWED) {
            return ResultCode.METHOD_NOT_ALLOWED;
        }
        if (status >= STATUS_CLIENT_ERROR_MIN && status < STATUS_SERVER_ERROR_MIN) {
            return ResultCode.PARAM_ERROR;
        }
        return ResultCode.SYSTEM_ERROR;
    }
}
