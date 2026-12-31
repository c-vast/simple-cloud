package com.vast.common.web.handler;

import com.vast.common.web.enums.ResultCode;
import com.vast.common.web.exception.BusinessException;
import com.vast.common.web.exception.GlobalException;
import com.vast.common.web.result.Result;
import com.vast.common.web.result.ResultWrapper;
import com.vast.common.web.util.I18nUtils;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.yaml.snakeyaml.constructor.DuplicateKeyException;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ValidationException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Copyright (C), 2020-2021, c-vast
 *
 * @version 1.0.0
 * @className: GlobalExceptionHandler
 * @author: hechenghao1998@foxmail.com
 * @createDate: 2021/7/18 1:08
 * @description: 全局异常处理
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String TRACE_ID = "traceId";

    @ExceptionHandler(GlobalException.class)
    public Result<?> globalExceptionHandler(GlobalException e, HttpServletRequest request) {
        log.error("发生异常 uri={}, method={}, code={}, message={}",
                request.getRequestURI(), request.getMethod(), e.getCode(), e.getMessage(), e);
        return ResultWrapper.failure(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(BusinessException.class)
    public Result<?> businessExceptionHandler(BusinessException e, HttpServletRequest request) {
        log.error("发生业务异常 uri={}, method={}, code={}, message={}",
                request.getRequestURI(), request.getMethod(), e.getCode(), e.getMessage(), e);
        return ResultWrapper.failure(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(value = DuplicateKeyException.class)
    public Result<?> handlerDuplicateKeyException(DuplicateKeyException e, HttpServletRequest request) {
        log.error("发生重复键异常 uri={}, method={}, message={}",
                request.getRequestURI(), request.getMethod(), e.getMessage(), e);
        return ResultWrapper.failure(ResultCode.DUPLICATE_KEY_ERROR);
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Result<?> handleNoHandlerFoundException(NoHandlerFoundException e, HttpServletRequest request) {
        log.warn("请求路径不存在 uri={}, method={}, message={}", request.getRequestURI(), request.getMethod(), e.getMessage());
        return ResultWrapper.failure(ResultCode.RESOURCE_NOT_FOUND);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public Result<?> handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException e, HttpServletRequest request) {
        log.warn("请求方法不支持 uri={}, method={}, message={}", request.getRequestURI(), request.getMethod(), e.getMessage());
        return ResultWrapper.failure(ResultCode.METHOD_NOT_ALLOWED);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    @ResponseStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
    public Result<?> handleHttpMediaTypeNotSupportedException(HttpMediaTypeNotSupportedException e, HttpServletRequest request) {
        log.warn("请求媒体类型不支持 uri={}, method={}, message={}", request.getRequestURI(), request.getMethod(), e.getMessage());
        return ResultWrapper.failure(ResultCode.PARAM_ERROR, I18nUtils.msg("common.media.type.not.supported"));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.PAYLOAD_TOO_LARGE)
    public Result<?> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException e,
                                                          HttpServletRequest request) {
        long maxBytes = e.getMaxUploadSize();
        String maxSize = maxBytes > 0
                ? String.format(Locale.ROOT, "%.1fMB", maxBytes / 1024.0 / 1024.0)
                : "配置上限";
        String message = "上传内容超过单次请求大小上限（" + maxSize + "），请按分片大小切片后上传";
        log.warn("上传内容超过大小限制 uri={}, method={}, maxBytes={}, message={}",
                request.getRequestURI(), request.getMethod(), maxBytes, e.getMessage());
        return ResultWrapper.failure(ResultCode.PARAM_ERROR, message);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<?> handlerException(Exception e, HttpServletRequest request) {
        log.error("发生异常 uri={}, method={}, message={}",
                request.getRequestURI(), request.getMethod(), e.getMessage(), e);
        return ResultWrapper.failure(ResultCode.SYSTEM_ERROR, (Object) MDC.get(TRACE_ID));
    }

    @ExceptionHandler(ValidationException.class)
    public Result<?> handlerValidationException(ValidationException e, HttpServletRequest request) {
        log.error("发生参数校验未通过异常 uri={}, method={}, message={}",
                request.getRequestURI(), request.getMethod(), e.getMessage(), e);
        return ResultWrapper.failure(ResultCode.PARAM_VALIDATION_ERROR, e.getMessage());
    }

    @ExceptionHandler(BindException.class)
    public Result<?> handleBindException(BindException e, HttpServletRequest request) {
        log.error("发生参数绑定异常 uri={}, method={}, message={}",
                request.getRequestURI(), request.getMethod(), e.getMessage(), e);
        return ResultWrapper.failure(ResultCode.PARAM_TYPE_BIND_ERROR,
                e.getAllErrors().isEmpty() ? null : e.getAllErrors().get(0).getDefaultMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<?> handleMethodArgumentNotValidException(MethodArgumentNotValidException e, HttpServletRequest request) {
        log.error("请求参数校验失败 uri={}, method={}, message={}",
                request.getRequestURI(), request.getMethod(), e.getMessage(), e);
        Map<String, String> errors = new HashMap<>(e.getBindingResult().getFieldErrorCount());
        e.getBindingResult().getFieldErrors().forEach(err ->
                errors.put(err.getField(), err.getDefaultMessage())
        );
        log.warn("参数校验失败 uri={}, method={}, errors={}", request.getRequestURI(), request.getMethod(), errors);
        return ResultWrapper.failure(ResultCode.PARAM_IS_INVALID,
                e.getBindingResult().getAllErrors().isEmpty()
                        ? null : e.getBindingResult().getAllErrors().get(0).getDefaultMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public Result<?> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        log.error("请求参数类型不匹配 uri={}, method={}, message={}",
                request.getRequestURI(), request.getMethod(), e.getMessage(), e);
        return ResultWrapper.failure(ResultCode.PARAM_TYPE_BIND_ERROR);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<?> handleHttpMessageNotReadableException(HttpMessageNotReadableException e, HttpServletRequest request) {
        log.error("请求体不可读 uri={}, method={}, message={}",
                request.getRequestURI(), request.getMethod(), e.getMessage(), e);
        return ResultWrapper.failure(ResultCode.FAILURE);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result<?> handleMissingServletRequestParameterException(MissingServletRequestParameterException e, HttpServletRequest request) {
        log.error("缺少请求参数 uri={}, method={}, message={}",
                request.getRequestURI(), request.getMethod(), e.getMessage(), e);
        return ResultWrapper.failure(ResultCode.PARAM_NOT_COMPLETE);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public Result<?> handleIllegalArgumentException(IllegalArgumentException e, HttpServletRequest request) {
        log.error("非法参数异常 uri={}, method={}, message={}",
                request.getRequestURI(), request.getMethod(), e.getMessage(), e);
        return ResultWrapper.failure(ResultCode.PARAM_ERROR, e.getMessage());
    }
}
