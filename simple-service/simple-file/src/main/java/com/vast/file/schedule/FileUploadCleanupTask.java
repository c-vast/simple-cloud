package com.vast.file.schedule;

import com.vast.file.properties.MinioProperties;
import com.vast.file.service.FileUploadService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 定时清理过期的断点续传会话与临时分片对象。
 */
@Slf4j
@Component
public class FileUploadCleanupTask {

    private final FileUploadService fileUploadService;
    private final MinioProperties properties;

    public FileUploadCleanupTask(FileUploadService fileUploadService, MinioProperties properties) {
        this.fileUploadService = fileUploadService;
        this.properties = properties;
    }

    @Scheduled(cron = "${minio.cleanup-cron:0 */10 * * * ?}")
    public void cleanup() {
        try {
            fileUploadService.cleanupExpiredSessions();
        } catch (Exception e) {
            log.warn("过期上传会话清理任务执行异常, cron={}", properties.getCleanupCron(), e);
        }
    }
}
