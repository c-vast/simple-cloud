package com.vast.file.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 断点续传上传会话。
 */
@Data
@TableName("t_file_upload_session")
public class FileUploadSessionDO {

    @TableId("upload_id")
    private String uploadId;
    private Long fileId;
    private String bucket;
    private String objectKey;
    private String tempPrefix;
    private String originalName;
    private String contentType;
    private Long totalSize;
    private Long partSize;
    private Integer partCount;
    private String status;
    private Long uploaderId;
    private String uploaderName;
    private Date expireTime;
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}
