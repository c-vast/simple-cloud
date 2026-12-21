package com.vast.common.web.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口级权限校验注解，要求用户具备指定权限标识之一。
 *
 * <p>依赖网关在请求头 X-Permissions 中透传的权限标识列表。
 */
@Documented
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequirePermission {

    /** 需要的权限标识，如 system:user:list */
    String[] value();
}
