package com.vast.common.web.aspect;

import com.vast.common.constant.HeaderConstants;
import com.vast.common.web.annotation.OperationLog;
import com.vast.common.web.audit.OperationLogRecord;
import com.vast.common.web.audit.OperationLogStore;
import com.vast.common.web.context.BaseContextHandler;
import com.vast.common.web.result.Result;
import com.vast.common.web.util.IpUtils;
import com.vast.common.web.util.RequestUtils;
import com.vast.common.web.util.SensitiveDataUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 操作审计日志切面，记录敏感写操作的操作人、模块、动作、参数、结果与耗时。
 * 参数序列化时自动对密码/令牌等敏感字段脱敏；具备 OperationLogStore 实现时异步落库。
 */
@Slf4j
@Aspect
@Component
public class OperationLogAspect {

    /** 内部 Feign 调用标记头，携带此头的请求跳过操作审计 */
    public static final String INTERNAL_CALL_HEADER = HeaderConstants.INTERNAL_CALL;

    private static final int CORE_POOL_SIZE = 1;
    private static final int MAX_POOL_SIZE = 2;
    private static final long KEEP_ALIVE_SECONDS = 60L;
    private static final int QUEUE_CAPACITY = 1024;
    private static final String AUDIT_THREAD_NAME = "operation-audit";
    private static final String EMPTY_PLACEHOLDER = "-";
    private static final String NULL_LITERAL = "null";

    private final ExecutorService executor = new ThreadPoolExecutor(
            CORE_POOL_SIZE, MAX_POOL_SIZE, KEEP_ALIVE_SECONDS, TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(QUEUE_CAPACITY),
            r -> {
                Thread t = new Thread(r, AUDIT_THREAD_NAME);
                t.setDaemon(true);
                return t;
            }, new ThreadPoolExecutor.DiscardPolicy());

    @Autowired(required = false)
    private ObjectProvider<OperationLogStore> logStoreProvider;

    @Around("@annotation(com.vast.common.web.annotation.OperationLog) "
            + "&& !@annotation(com.vast.common.web.annotation.DisableOperationLog) "
            + "&& !@within(com.vast.common.web.annotation.DisableOperationLog)")
    public Object logOperation(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Class<?> targetClass = joinPoint.getTarget().getClass();
        Method method = AopUtils.getMostSpecificMethod(signature.getMethod(), targetClass);
        OperationLog annotation = AnnotatedElementUtils.findMergedAnnotation(method, OperationLog.class);
        if (annotation == null
                || AnnotatedElementUtils.hasAnnotation(method, com.vast.common.web.annotation.DisableOperationLog.class)
                || AnnotatedElementUtils.hasAnnotation(targetClass, com.vast.common.web.annotation.DisableOperationLog.class)) {
            return joinPoint.proceed();
        }

        HttpServletRequest request = null;
        try {
            request = RequestUtils.getRequest();
        } catch (IllegalStateException e) {
            log.debug("非 Web 上下文，跳过请求信息获取", e);
        }
        // 内部 Feign 调用由调用方打标，跳过以避免重复审计
        if (request != null && Boolean.parseBoolean(request.getHeader(INTERNAL_CALL_HEADER))) {
            return joinPoint.proceed();
        }

        OperationLogRecord record = new OperationLogRecord();
        String operatorId = cleanNull(String.valueOf(BaseContextHandler.get(BaseContextHandler.KEY_CURRENT_USER_ID)));
        String operator = cleanNull(String.valueOf(BaseContextHandler.get(BaseContextHandler.KEY_CURRENT_USER)));
        record.setOperatorId(operatorId);
        record.setOperator(operator);
        record.setUri(EMPTY_PLACEHOLDER);
        record.setMethod(EMPTY_PLACEHOLDER);
        record.setIp(EMPTY_PLACEHOLDER);
        if (request != null) {
            record.setUri(request.getRequestURI());
            record.setMethod(request.getMethod());
            record.setIp(IpUtils.getClientIp(request));
        }
        record.setModule(annotation.module());
        record.setAction(annotation.action());
        record.setParams(SensitiveDataUtils.serializeArgs(joinPoint.getArgs(), annotation.sensitiveArgs()));

        long start = System.currentTimeMillis();
        boolean success = true;
        String errorMsg = null;
        Object result;
        try {
            result = joinPoint.proceed();
            if (result instanceof Result && Boolean.FALSE.equals(((Result<?>) result).getSuccess())) {
                success = false;
                errorMsg = ((Result<?>) result).getMessage();
            }
        } catch (Throwable e) {
            success = false;
            errorMsg = e.getMessage();
            throw e;
        } finally {
            record.setSuccess(success);
            record.setError(errorMsg);
            record.setCostMs(System.currentTimeMillis() - start);
            publish(record);
        }
        return result;
    }

    private void publish(OperationLogRecord record) {
        log.info("OPERATION_AUDIT {}", record);
        if (logStoreProvider == null) {
            return;
        }
        OperationLogStore store = logStoreProvider.getIfAvailable();
        if (store == null) {
            return;
        }
        try {
            executor.execute(() -> {
                try {
                    store.save(record);
                } catch (Exception e) {
                    log.warn("异步保存操作审计日志失败", e);
                }
            });
        } catch (Exception e) {
            log.warn("提交操作审计日志异步任务失败", e);
        }
    }

    private String cleanNull(String value) {
        return NULL_LITERAL.equals(value) ? null : value;
    }
}
