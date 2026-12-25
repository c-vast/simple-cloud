package com.vast.system.schedule;

import com.vast.system.service.SysOperationLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 审计日志定时清理任务：默认每天凌晨 3 点清理超过保留天数的记录。
 */
@Slf4j
@Component
public class OperationLogCleanupTask {

    @Autowired
    private SysOperationLogService operationLogService;

    /** 保留天数，默认 90 天 */
    @Value("${audit.log.retention-days:90}")
    private int retentionDays;

    @Scheduled(cron = "${audit.log.clean-cron:0 0 3 * * ?}")
    public void cleanExpired() {
        try {
            int deleted = operationLogService.cleanExpired(retentionDays);
            if (deleted > 0) {
                log.info("清理过期操作审计日志 {} 条，保留天数={}", deleted, retentionDays);
            }
        } catch (Exception e) {
            log.error("清理过期操作审计日志失败, retentionDays={}", retentionDays, e);
        }
    }
}
