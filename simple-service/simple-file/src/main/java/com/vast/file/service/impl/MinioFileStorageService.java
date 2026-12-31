package com.vast.file.service.impl;

import com.vast.common.web.enums.ResultCode;
import com.vast.common.web.exception.BusinessException;
import com.vast.file.dto.ObjectMetadata;
import com.vast.file.service.FileStorageService;
import io.minio.ComposeObjectArgs;
import io.minio.ComposeSource;
import io.minio.GetObjectArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.ObjectWriteResponse;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectsArgs;
import io.minio.Result;
import io.minio.StatObjectArgs;
import io.minio.StatObjectResponse;
import io.minio.errors.ErrorResponseException;
import io.minio.http.Method;
import io.minio.messages.DeleteError;
import io.minio.messages.DeleteObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 基于 MinIO Java SDK 8.5.13 的对象存储实现。
 *
 * <p>S3 协议的分片上传在 MinIO Java SDK 中未直接暴露，因此断点续传采用
 * 「分片对象上传 + composeObject 合并」方式：已上传的分片独立保存为对象，
 * 合并时由 MinIO 服务端通过 S3 multipart copy 完成，避免重复上传已有分片。
 */
@Slf4j
@Service
public class MinioFileStorageService implements FileStorageService {

    private final MinioClient minioClient;

    public MinioFileStorageService(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

    @Override
    public String putObject(String bucket, String objectKey, InputStream data, long size, String contentType) {
        try {
            PutObjectArgs.Builder builder = PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(objectKey)
                    .stream(data, size, 0);
            if (StringUtils.hasText(contentType)) {
                builder.contentType(contentType);
            }
            ObjectWriteResponse response = minioClient.putObject(builder.build());
            return response.etag();
        } catch (Exception e) {
            throw storageError("上传对象失败", bucket, objectKey, e);
        }
    }

    @Override
    public ObjectMetadata statObject(String bucket, String objectKey) {
        try {
            StatObjectResponse response = minioClient.statObject(StatObjectArgs.builder()
                    .bucket(bucket).object(objectKey).build());
            return new ObjectMetadata(response.size(), response.etag(), response.contentType());
        } catch (ErrorResponseException e) {
            if (e.response() != null && e.response().code() == 404) {
                return null;
            }
            throw storageError("查询对象元信息失败", bucket, objectKey, e);
        } catch (Exception e) {
            throw storageError("查询对象元信息失败", bucket, objectKey, e);
        }
    }

    @Override
    public InputStream getObject(String bucket, String objectKey, Long offset, Long length) {
        try {
            GetObjectArgs.Builder builder = GetObjectArgs.builder().bucket(bucket).object(objectKey);
            if (offset != null) {
                builder.offset(offset);
            }
            if (length != null) {
                builder.length(length);
            }
            return minioClient.getObject(builder.build());
        } catch (ErrorResponseException e) {
            if (e.response() != null && e.response().code() == 404) {
                throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND.getCode(), "文件不存在");
            }
            throw storageError("读取对象失败", bucket, objectKey, e);
        } catch (Exception e) {
            throw storageError("读取对象失败", bucket, objectKey, e);
        }
    }

    @Override
    public String composeObject(String bucket, String objectKey, Map<Integer, String> partObjects) {
        try {
            Map<Integer, String> sorted = new TreeMap<>(partObjects);
            List<ComposeSource> sources = new ArrayList<>(sorted.size());
            for (Map.Entry<Integer, String> entry : sorted.entrySet()) {
                sources.add(ComposeSource.builder()
                        .bucket(bucket)
                        .object(entry.getValue())
                        .build());
            }
            ObjectWriteResponse response = minioClient.composeObject(ComposeObjectArgs.builder()
                    .bucket(bucket)
                    .object(objectKey)
                    .sources(sources)
                    .build());
            return response.etag();
        } catch (Exception e) {
            throw storageError("合并分片失败", bucket, objectKey, e);
        }
    }

    @Override
    public void removeObjects(String bucket, Collection<String> objectKeys) {
        if (objectKeys == null || objectKeys.isEmpty()) {
            return;
        }
        try {
            List<DeleteObject> objects = new ArrayList<>(objectKeys.size());
            for (String key : objectKeys) {
                objects.add(new DeleteObject(key));
            }
            for (Result<DeleteError> result : minioClient.removeObjects(
                    RemoveObjectsArgs.builder().bucket(bucket).objects(objects).build())) {
                DeleteError error = result.get();
                log.warn("删除 MinIO 对象失败, bucket={}, object={}, message={}",
                        bucket, error.objectName(), error.message());
            }
        } catch (Exception e) {
            throw storageError("删除对象失败", bucket, "", e);
        }
    }

    @Override
    public String getPresignedUrl(String bucket, String objectKey, Method method, int expireSeconds) {
        try {
            return minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .method(method)
                    .bucket(bucket)
                    .object(objectKey)
                    .expiry(expireSeconds)
                    .build());
        } catch (Exception e) {
            throw storageError("生成预签名 URL 失败", bucket, objectKey, e);
        }
    }

    private BusinessException storageError(String action, String bucket, String objectKey, Exception e) {
        log.error("{} , bucket={}, object={}", action, bucket, objectKey, e);
        return new BusinessException(ResultCode.REMOTE_CALL_FAILED.getCode(),
                action + "：" + e.getMessage(), e);
    }
}
