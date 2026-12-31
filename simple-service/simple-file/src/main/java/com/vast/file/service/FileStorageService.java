package com.vast.file.service;

import com.vast.file.dto.ObjectMetadata;
import io.minio.http.Method;

import java.io.InputStream;
import java.util.Collection;
import java.util.Map;

/**
 * 对象存储抽象，底层基于 MinIO Java SDK。
 */
public interface FileStorageService {

    /** 上传单个对象，返回 ETag */
    String putObject(String bucket, String objectKey, InputStream data, long size, String contentType);

    /** 查询对象元信息，对象不存在时返回 null */
    ObjectMetadata statObject(String bucket, String objectKey);

    /** 读取对象（支持 offset/length 范围读取） */
    InputStream getObject(String bucket, String objectKey, Long offset, Long length);

    /** 按分片序号升序合并多个临时分片对象为最终对象，返回合并后 ETag */
    String composeObject(String bucket, String objectKey, Map<Integer, String> partObjects);

    /** 批量删除对象（忽略不存在的对象） */
    void removeObjects(String bucket, Collection<String> objectKeys);

    /** 生成预签名访问 URL */
    String getPresignedUrl(String bucket, String objectKey, Method method, int expireSeconds);
}
