package com.vast.file.support;

import com.vast.common.web.context.BaseContextHandler;
import com.vast.file.dto.FileInfoDTO;
import com.vast.file.entity.FileInfoDO;
import lombok.extern.slf4j.Slf4j;

/**
 * 文件 DO/DTO 转换与当前用户解析。
 */
@Slf4j
public final class FileAssembler {

    private FileAssembler() {
    }

    public static FileInfoDTO toDTO(FileInfoDO info) {
        FileInfoDTO dto = new FileInfoDTO();
        dto.setId(info.getId());
        dto.setOriginalName(info.getOriginalName());
        dto.setContentType(info.getContentType());
        dto.setFileSize(info.getFileSize());
        dto.setEtag(info.getEtag());
        dto.setUploaderId(info.getUploaderId());
        dto.setUploaderName(info.getUploaderName());
        dto.setCreateTime(info.getCreateTime());
        dto.setDownloadUrl("/api/files/file/download/" + info.getId());
        return dto;
    }

    public static Long currentUserId() {
        Object value = BaseContextHandler.get(BaseContextHandler.KEY_CURRENT_USER_ID);
        if (value == null) {
            return null;
        }
        try {
            return Long.valueOf(value.toString());
        } catch (NumberFormatException e) {
            log.warn("当前用户ID格式非法: {}", value);
            return null;
        }
    }

    public static String currentUserName() {
        Object value = BaseContextHandler.get(BaseContextHandler.KEY_CURRENT_USER);
        return value == null ? null : value.toString();
    }
}
