package com.vast.common.web.audit;

/**
 * 操作审计日志持久化扩展点。
 * 由具备数据源的服务提供实现；未提供的服务（如 simple-auth）仅输出日志不落库。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
public interface OperationLogStore {

    /**
     * 保存一条操作审计日志。
     *
     * @param record 操作审计日志记录
     */
    void save(OperationLogRecord record);
}
