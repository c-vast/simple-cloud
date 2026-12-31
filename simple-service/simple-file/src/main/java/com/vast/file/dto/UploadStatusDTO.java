package com.vast.file.dto;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 断点续传上传进度。
 */
@Data
public class UploadStatusDTO {

    private String uploadId;
    private String originalName;
    private Long totalSize;
    private Long partSize;
    private Integer partCount;
    private List<Integer> uploadedParts;
    private Long uploadedSize;
    private Boolean completed;
    private String status;
    private Date expireTime;
    /** 合并完成后返回的文件 ID */
    private Long fileId;
}
