package com.vast.file.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * MinIO 对象元信息。
 */
@Data
@AllArgsConstructor
public class ObjectMetadata {

    private long size;
    private String etag;
    private String contentType;
}
