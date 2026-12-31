package com.vast.file.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vast.common.util.IdUtils;
import com.vast.common.web.enums.ResultCode;
import com.vast.common.web.exception.BusinessException;
import com.vast.file.dto.DownloadResult;
import com.vast.file.dto.FileInfoDTO;
import com.vast.file.dto.ObjectMetadata;
import com.vast.file.entity.FileInfoDO;
import com.vast.file.mapper.FileInfoMapper;
import com.vast.file.properties.MinioProperties;
import com.vast.file.service.FileService;
import com.vast.file.service.FileStorageService;
import com.vast.file.support.FileAssembler;
import com.vast.file.support.FileKeys;
import com.vast.file.support.RangeParser;
import io.minio.http.Method;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.Collections;
import java.util.stream.Collectors;

/**
 * 文件基础服务实现。
 */
@Service
public class FileServiceImpl implements FileService {

    private final FileInfoMapper fileInfoMapper;
    private final FileStorageService fileStorageService;
    private final MinioProperties properties;

    public FileServiceImpl(FileInfoMapper fileInfoMapper, FileStorageService fileStorageService,
                           MinioProperties properties) {
        this.fileInfoMapper = fileInfoMapper;
        this.fileStorageService = fileStorageService;
        this.properties = properties;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FileInfoDTO upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "上传文件不能为空");
        }
        if (file.getSize() > properties.getMaxFileSize()) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(),
                    "文件大小超出上限 " + properties.getMaxFileSize() + " 字节");
        }
        String originalName = FileKeys.sanitizeFileName(file.getOriginalFilename());
        String contentType = FileKeys.normalizeContentType(file.getContentType());
        long fileId = IdUtils.getSnowflakeId();
        String objectKey = FileKeys.buildObjectKey(fileId, originalName);

        String etag;
        try (InputStream inputStream = file.getInputStream()) {
            etag = fileStorageService.putObject(properties.getBucket(), objectKey,
                    inputStream, file.getSize(), contentType);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR.getCode(), "读取上传文件失败：" + e.getMessage(), e);
        }

        FileInfoDO info = new FileInfoDO();
        info.setId(fileId);
        info.setBucket(properties.getBucket());
        info.setObjectKey(objectKey);
        info.setOriginalName(originalName);
        info.setContentType(contentType);
        info.setFileSize(file.getSize());
        info.setEtag(etag);
        info.setUploaderId(FileAssembler.currentUserId());
        info.setUploaderName(FileAssembler.currentUserName());
        fileInfoMapper.insert(info);
        return FileAssembler.toDTO(info);
    }

    @Override
    public FileInfoDTO getInfo(Long fileId) {
        return FileAssembler.toDTO(getRequiredInfo(fileId));
    }

    @Override
    public Page<FileInfoDTO> page(String keyword, long current, long size) {
        LambdaQueryWrapper<FileInfoDO> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(FileInfoDO::getOriginalName, keyword.trim());
        }
        wrapper.orderByDesc(FileInfoDO::getCreateTime);
        Page<FileInfoDO> entityPage = fileInfoMapper.selectPage(new Page<>(current, size), wrapper);
        Page<FileInfoDTO> dtoPage = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
        dtoPage.setRecords(entityPage.getRecords().stream()
                .map(FileAssembler::toDTO)
                .collect(Collectors.toList()));
        return dtoPage;
    }

    @Override
    public DownloadResult prepareDownload(Long fileId, String rangeHeader) {
        FileInfoDO info = getRequiredInfo(fileId);
        ObjectMetadata metadata = fileStorageService.statObject(info.getBucket(), info.getObjectKey());
        if (metadata == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND.getCode(), "MinIO 中未找到对应文件对象");
        }
        long totalSize = metadata.getSize();
        RangeParser.Range range;
        try {
            range = RangeParser.parse(rangeHeader, totalSize);
        } catch (IllegalArgumentException e) {
            return DownloadResult.invalidRange(totalSize);
        }

        long start = range == null ? 0 : range.getStart();
        long end = range == null ? totalSize - 1 : range.getEnd();
        long length = range == null ? totalSize : (end - start + 1);
        // MinIO SDK 的 GetObjectArgs.length 必须大于 0，空文件按全量对象读取
        InputStream stream = length > 0
                ? fileStorageService.getObject(info.getBucket(), info.getObjectKey(), start, length)
                : fileStorageService.getObject(info.getBucket(), info.getObjectKey(), null, null);

        DownloadResult result = new DownloadResult();
        result.setStream(stream);
        result.setTotalSize(totalSize);
        result.setStart(start);
        result.setEnd(end);
        result.setContentLength(length);
        result.setContentType(StringUtils.hasText(info.getContentType())
                ? info.getContentType() : metadata.getContentType());
        result.setOriginalName(info.getOriginalName());
        result.setEtag(metadata.getEtag());
        return result;
    }

    @Override
    public String getPresignedDownloadUrl(Long fileId) {
        FileInfoDO info = getRequiredInfo(fileId);
        return fileStorageService.getPresignedUrl(info.getBucket(), info.getObjectKey(),
                Method.GET, properties.getPresignExpireSeconds());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long fileId) {
        FileInfoDO info = getRequiredInfo(fileId);
        fileStorageService.removeObjects(info.getBucket(), Collections.singletonList(info.getObjectKey()));
        fileInfoMapper.deleteById(fileId);
    }

    private FileInfoDO getRequiredInfo(Long fileId) {
        if (fileId == null) {
            throw new BusinessException(ResultCode.PARAM_IS_BLANK.getCode(), "文件ID不能为空");
        }
        FileInfoDO info = fileInfoMapper.selectById(fileId);
        if (info == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND.getCode(), "文件不存在");
        }
        return info;
    }
}
