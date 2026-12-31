package com.vast.file.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.vast.common.base.entity.BaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 断点续传已上传分片记录。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_file_upload_part")
public class FileUploadPartDO extends BaseDO<Long, FileUploadPartDO> {

    private String uploadId;
    private Integer partNumber;
    private Long fileSize;
    private String etag;
}
