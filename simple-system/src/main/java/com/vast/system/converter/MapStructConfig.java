package com.vast.system.converter;

import org.mapstruct.InjectionStrategy;
import org.mapstruct.MapperConfig;
import org.mapstruct.ReportingPolicy;

/**
 * simple-system 模块 MapStruct 全局配置。
 *
 * <p>映射器由 Spring 容器管理并通过构造器注入；目标字段若未显式映射或忽略则编译失败，
 * 避免新增字段时被静默遗漏。
 */
@MapperConfig(
        componentModel = "spring",
        injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface MapStructConfig {
}
