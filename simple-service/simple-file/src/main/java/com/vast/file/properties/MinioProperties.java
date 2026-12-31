package com.vast.file.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * MinIO 对象存储配置属性。
 *
 * <p>对应服务端版本 RELEASE.2025-04-22T22-12-26Z，Java SDK 8.5.13。
 */
@Data
@Component
@ConfigurationProperties(prefix = "minio")
public class MinioProperties {

    /** S3 API 地址，如 http://127.0.0.1:9000 */
    private String endpoint;

    /** Access Key */
    private String accessKey;

    /** Secret Key */
    private String secretKey;

    /** 默认存储桶 */
    private String bucket = "simple-file";

    /** 断点续传分片大小（字节），除最后一片外不得低于 5MB */
    private long partSize = 10L * 1024 * 1024;

    /** 允许上传的最大文件大小（字节） */
    private long maxFileSize = 10L * 1024 * 1024 * 1024;

    /** 上传会话有效期（小时） */
    private int sessionExpireHours = 24;

    /** 过期会话清理 cron */
    private String cleanupCron = "0 */10 * * * ?";

    /** 预签名 URL 有效期（秒） */
    private int presignExpireSeconds = 3600;

    /** MinIO composeObject 要求非末尾分片至少 5MB */
    public static final long MIN_PART_SIZE = 5L * 1024 * 1024;

    /** S3 单次合并最大分片数 */
    public static final int MAX_PART_COUNT = 10000;

    public void validate() {
        if (endpoint == null || endpoint.trim().isEmpty()) {
            throw new IllegalStateException("minio.endpoint 不能为空");
        }
        if (accessKey == null || secretKey == null) {
            throw new IllegalStateException("minio.access-key / minio.secret-key 不能为空");
        }
        if (bucket == null || bucket.trim().isEmpty()) {
            throw new IllegalStateException("minio.bucket 不能为空");
        }
        if (partSize < MIN_PART_SIZE) {
            throw new IllegalStateException("minio.part-size 不得小于 5MB（5242880 字节）");
        }
        if (partSize <= 0 || maxFileSize <= 0 || maxFileSize < partSize) {
            throw new IllegalStateException("minio.max-file-size 配置不合法");
        }
        if ((maxFileSize + partSize - 1) / partSize > MAX_PART_COUNT) {
            throw new IllegalStateException("max-file-size / part-size 不得超过 10000 个分片，请增大 part-size");
        }
        if (sessionExpireHours <= 0) {
            throw new IllegalStateException("minio.session-expire-hours 必须大于 0");
        }
    }

    /** 按分片大小计算总片数（向上取整，空文件按 1 片处理） */
    public int calcPartCount(long totalSize) {
        if (totalSize <= 0) {
            return 1;
        }
        return (int) ((totalSize + partSize - 1) / partSize);
    }

    /** 计算指定分片序号的期望字节数（从 1 开始） */
    public long calcPartSize(long totalSize, int partNumber) {
        long start = (long) (partNumber - 1) * partSize;
        if (start >= totalSize) {
            return 0;
        }
        return Math.min(partSize, totalSize - start);
    }
}
