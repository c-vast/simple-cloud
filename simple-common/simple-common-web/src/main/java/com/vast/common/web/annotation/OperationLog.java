package com.vast.common.web.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作审计日志注解，标注需要记录审计日志的写操作方法。
 * 由 OperationLogAspect 环绕记录操作人、模块、动作、参数、结果与耗时。
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD})
public @interface OperationLog {

    /** 操作模块，如 "用户管理" */
    String module() default "";

    /** 操作动作，如 "修改密码"、"删除用户" */
    String action() default "";

    /**
     * 需要整体脱敏的方法参数下标（从 0 开始）。
     * 用于登录密码等以独立字符串参数传入、无法通过字段名识别敏感字段的场景。
     */
    int[] sensitiveArgs() default {};
}
