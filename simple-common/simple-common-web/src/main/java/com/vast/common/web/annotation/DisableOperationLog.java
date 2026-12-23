package com.vast.common.web.annotation;

import java.lang.annotation.*;

/**
 * 跳过操作审计日志，可标注在方法或类上。
 * 用于排除内部 Feign 调用、上报接口等无需/重复审计的入口。
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface DisableOperationLog {
}
