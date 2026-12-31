package com.vast.user.dto;

import lombok.Data;

/**
 * 文件服务返回的文件元数据（仅保留用户服务所需字段）。
 */
@Data
public class FileInfoDTO {

    private Long id;
    private String originalName;
    private String contentType;
    private Long fileSize;
    private String downloadUrl;
}
