package com.vast.common.web.audit;

/**
 * 操作审计日志持久化扩展点。
 * 由具备数据源的服务提供实现；未提供的服务（如 simple-auth）仅输出日志不落库。
 */
public interface OperationLogStore {

    void save(OperationLogRecord record);
}
