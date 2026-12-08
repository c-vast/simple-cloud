package com.vast.common.web.handler;

import com.vast.common.web.enums.ResultCode;
import com.vast.common.web.exception.BusinessException;
import com.vast.common.web.exception.GlobalException;
import com.vast.common.web.result.Result;
import com.vast.common.web.result.ResultWapper;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.yaml.snakeyaml.constructor.DuplicateKeyException;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ValidationException;
import java.util.HashMap;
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
    @ExceptionHandler(GlobalException.class)
    public Result<?> globalExceptionHandler(GlobalException e, HttpServletRequest request) {
        log.error("发生异常：{} -> {}", e.getCode(), e.getMessage(),e);
        return ResultWapper.failure(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(BusinessException.class)
    public Result<?> businessExceptionExceptionHandler(BusinessException e, HttpServletRequest request) {
        log.error("发生业务异常：{} -> {}", e.getCode(), e.getMessage(),e);
        return ResultWapper.failure(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(value = DuplicateKeyException.class)
    public Result<?> handlerDuplicateKeyException(DuplicateKeyException e, HttpServletRequest request) {
        log.error("发生重复键异常：{}",e.getMessage(), e);
        return ResultWapper.failure(ResultCode.DUPLICATE_KEY_ERROR);
    }

    @ExceptionHandler(Throwable.class)
    public Result<?> handlerThrowable(Throwable e, HttpServletRequest request) {
        log.error("发生未知异常：{}",e.getMessage(), e);
        return ResultWapper.failure(ResultCode.SYSTEM_ERROR);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<?> handlerException(Exception e, HttpServletRequest request) {
        log.error("发生异常：{}",e.getMessage(), e);
        return ResultWapper.failure(ResultCode.SYSTEM_ERROR, (Object) MDC.get("traceId"));
    }

    @ExceptionHandler(ValidationException.class)
    public Result<?> handlerValidationException(ValidationException e, HttpServletRequest request) {
        log.error("发生参数校验未通过异常：{}",e.getMessage(), e);
        return ResultWapper.failure(ResultCode.PARAM_VALIDATION_ERROR,e.getMessage());
    }

    @ExceptionHandler(BindException.class)
    public Result<?> handleBindException(BindException e, HttpServletRequest request) {
        log.error("发生参数绑定异常：{}",e.getMessage(), e);
        return ResultWapper.failure(ResultCode.PARAM_TYPE_BIND_ERROR,e.getAllErrors().get(0).getDefaultMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<?> handleMethodArgumentNotValidException(MethodArgumentNotValidException e, HttpServletRequest request) {
        log.error("请求接口MethodArgumentNotValidException异常：{}",e.getMessage(),e);
        Map<String, String> errors = new HashMap<>();
        e.getBindingResult().getFieldErrors().forEach(err ->
                errors.put(err.getField(), err.getDefaultMessage())
        );
        log.warn("参数校验失败：{}", errors);
        return ResultWapper.failure(ResultCode.PARAM_IS_INVALID,e.getBindingResult().getAllErrors().get(0).getDefaultMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public Result<?> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        log.error("请求接口MethodArgumentTypeMismatchException异常：{}",e.getMessage(),e);
        return ResultWapper.failure(ResultCode.PARAM_TYPE_BIND_ERROR);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<?> handleHttpMessageNotReadableException(HttpMessageNotReadableException e, HttpServletRequest request) {
        log.error("请求接口HttpMessageNotReadableException异常：{}",e.getMessage(),e);
        return ResultWapper.failure(ResultCode.FAILURE);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result<?> handleMissingServletRequestParameterException(MissingServletRequestParameterException e, HttpServletRequest request) {
        log.error("请求接口MissingServletRequestParameterException异常：{}",e.getMessage(),e);
        return ResultWapper.failure(ResultCode.PARAM_NOT_COMPLETE);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public Result<?> handleIllegalArgumentException(IllegalArgumentException e,HttpServletRequest request){
        log.error("请求接口IllegalArgumentException异常：{}",e.getMessage(),e);
        return ResultWapper.failure(ResultCode.PARAM_ERROR,e.getMessage());
    }
}
