package com.vast.common.web.aspect;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vast.common.constant.HeaderConstants;
import com.vast.common.web.annotation.RequirePermission;
import com.vast.common.web.enums.ResultCode;
import com.vast.common.web.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 接口级权限校验切面，校验网关透传的权限标识。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Slf4j
@Aspect
@Component
@Order(1)
public class PermissionAspect {

    private static final String HEADER_PERMISSIONS = HeaderConstants.PERMISSIONS;
    private static final String SUPER_ADMIN_PERMISSION = "*:*:*";

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 校验当前请求是否具备目标方法要求的权限。
     *
     * @param joinPoint 连接点
     * @throws BusinessException 权限不足时抛出
     */
    @Before("@annotation(com.vast.common.web.annotation.RequirePermission) || "
            + "@within(com.vast.common.web.annotation.RequirePermission)")
    public void check(JoinPoint joinPoint) {
        RequirePermission requirePermission = resolveAnnotation(joinPoint);
        if (requirePermission == null) {
            return;
        }
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return;
        }
        HttpServletRequest request = attributes.getRequest();
        String header = request.getHeader(HEADER_PERMISSIONS);
        Set<String> owned = parsePermissions(header);

        // 超管通配权限，放行
        if (owned.contains(SUPER_ADMIN_PERMISSION)) {
            return;
        }

        boolean matched = Arrays.stream(requirePermission.value()).anyMatch(owned::contains);
        if (!matched) {
            log.warn("权限校验失败, uri={}, required={}", request.getRequestURI(),
                    Arrays.toString(requirePermission.value()));
            throw new BusinessException(ResultCode.NO_PERMISSION);
        }
    }

    /**
     * 通过反射解析注解，避免切面表达式绑定参数在 @annotation/@within 混合场景下为 null。
     */
    private RequirePermission resolveAnnotation(JoinPoint joinPoint) {
        if (!(joinPoint.getSignature() instanceof MethodSignature)) {
            return null;
        }
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Object target = joinPoint.getTarget();
        if (target != null) {
            method = AopUtils.getMostSpecificMethod(method, target.getClass());
        }
        RequirePermission annotation = AnnotatedElementUtils.findMergedAnnotation(method, RequirePermission.class);
        if (annotation != null) {
            return annotation;
        }
        if (target != null) {
            return AnnotatedElementUtils.findMergedAnnotation(target.getClass(), RequirePermission.class);
        }
        return null;
    }

    private Set<String> parsePermissions(String header) {
        if (header == null || header.isEmpty()) {
            return Collections.emptySet();
        }
        try {
            List<String> list = objectMapper.readValue(header, new TypeReference<List<String>>() {
            });
            return new HashSet<>(list);
        } catch (Exception e) {
            log.error("解析权限请求头失败, header={}", header, e);
            return Collections.emptySet();
        }
    }
}
