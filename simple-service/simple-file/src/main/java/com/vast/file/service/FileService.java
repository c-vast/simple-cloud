package com.vast.file.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vast.file.dto.DownloadResult;
import com.vast.file.dto.FileInfoDTO;
import io.minio.http.Method;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件基础服务：上传、下载（含 Range 断点下载）、元数据管理与删除。
 */
public interface FileService {

    /** 单次直传文件（适用于小文件） */
    FileInfoDTO upload(MultipartFile file);

    /** 查询文件元数据 */
    FileInfoDTO getInfo(Long fileId);

    /** 分页查询文件列表 */
    Page<FileInfoDTO> page(String keyword, long current, long size);

    /** 构造下载结果，支持 HTTP Range 请求 */
    DownloadResult prepareDownload(Long fileId, String rangeHeader);

    /** 生成临时下载预签名 URL */
    String getPresignedDownloadUrl(Long fileId);

    /** 删除文件（删除 MinIO 对象并逻辑删除元数据） */
    void delete(Long fileId);
}
