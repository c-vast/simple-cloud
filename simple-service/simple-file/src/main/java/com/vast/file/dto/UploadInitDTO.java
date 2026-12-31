package com.vast.file.dto;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 断点续传初始化（或复用已有会话）响应。
 */
@Data
public class UploadInitDTO {

    private String uploadId;
    private Long fileId;
    private Long partSize;
    private Integer partCount;
    /** 已成功上传的分片序号，用于客户端跳过这些分片 */
    private List<Integer> uploadedParts;
    private Date expireTime;
    /** true 表示复用了未过期的上传会话 */
    private Boolean resumed;
}
