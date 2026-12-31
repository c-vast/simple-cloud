package com.vast.file.service;

import com.vast.file.dto.FileInfoDTO;
import com.vast.file.dto.UploadInitDTO;
import com.vast.file.dto.UploadPartDTO;
import com.vast.file.dto.UploadStatusDTO;
import com.vast.file.vo.UploadInitVO;
import org.springframework.web.multipart.MultipartFile;

/**
 * 断点续传服务：分片上传、进度查询、合并与取消。
 */
public interface FileUploadService {

    /** 初始化上传会话；如同名同大小文件存在未过期会话则复用并返回已上传分片 */
    UploadInitDTO initUpload(UploadInitVO vo, Long uploaderId, String uploaderName);

    /** 上传指定分片（支持重复上传同一分片，幂等覆盖） */
    UploadPartDTO uploadPart(String uploadId, int partNumber, MultipartFile partFile);

    /** 查询上传进度与已上传分片列表 */
    UploadStatusDTO getUploadStatus(String uploadId);

    /** 校验并合并全部已上传分片，生成文件元数据 */
    FileInfoDTO completeUpload(String uploadId);

    /** 取消上传并清理临时分片 */
    void abortUpload(String uploadId);

    /** 清理已过期的上传会话及临时分片 */
    void cleanupExpiredSessions();
}
