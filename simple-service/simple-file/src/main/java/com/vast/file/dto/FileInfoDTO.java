package com.vast.file.dto;

import lombok.Data;

import java.util.Date;

/**
 * 文件元数据响应。
 */
@Data
public class FileInfoDTO {

    private Long id;
    private String originalName;
    private String contentType;
    private Long fileSize;
    private String etag;
    private Long uploaderId;
    private String uploaderName;
    private Date createTime;
    /** 下载路径：/api/files/file/download/{id} */
    private String downloadUrl;
}
