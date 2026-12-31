package com.vast.file.dto;

import lombok.Data;

/**
 * 分片上传结果。
 */
@Data
public class UploadPartDTO {

    private String uploadId;
    private Integer partNumber;
    private Long partSize;
    private String etag;
    private Boolean uploaded;
}
