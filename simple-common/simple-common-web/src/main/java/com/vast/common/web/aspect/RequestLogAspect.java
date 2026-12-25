package com.vast.common.web.aspect;

import com.vast.common.web.util.IpUtils;
import com.vast.common.web.util.RequestUtils;
import com.vast.common.web.util.SensitiveDataUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;

/**
 * 请求日志切面，记录请求地址、方法、参数、耗时与脱敏后的响应。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Slf4j
@Aspect
@Component
public class RequestLogAspect {

    /** 控制器公共方法切点 */
    @Pointcut("execution(public * com.vast.*.controller.*.*(..)) && !@annotation(com.vast.common.web.annotation.DisableRequestLog))")
    public void log() {
    }

    @Before("log()")
    public void doBefore(JoinPoint joinPoint) {
        HttpServletRequest request = RequestUtils.getRequest();
        log.info("REQUEST URL : {}", request.getRequestURL().toString());
        log.info("HTTP METHOD : {}", request.getMethod());
        log.info("IP : {}", IpUtils.getClientIp(request));
        log.info("CLASS METHOD : {}.{}", joinPoint.getSignature().getDeclaringTypeName(), joinPoint.getSignature().getName());
        log.info("PARAMETER : {}", SensitiveDataUtils.serializeArgs(joinPoint.getArgs()));
    }

    @Around("log()")
    public Object doAround(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = proceedingJoinPoint.proceed();
        long endTime = System.currentTimeMillis();
        log.info("TIME CONSUMING : {}", endTime - startTime);
        return result;
    }

    @AfterReturning(pointcut = "log()", returning = "object")
    public void doAfterReturning(Object object) {
        log.info("response={}", SensitiveDataUtils.serializeResult(object));
    }
}
