package com.vast.file.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vast.common.base.entity.BaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 文件元数据。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_file_info")
public class FileInfoDO extends BaseDO<Long, FileInfoDO> {

    private String bucket;
    private String objectKey;
    private String originalName;
    private String contentType;
    private Long fileSize;
    private String etag;
    private Long uploaderId;
    private String uploaderName;
    @TableLogic
    @TableField("deleted")
    private Integer deleted;
}
