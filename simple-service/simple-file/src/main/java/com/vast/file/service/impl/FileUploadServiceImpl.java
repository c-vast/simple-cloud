package com.vast.file.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vast.common.util.IdUtils;
import com.vast.common.web.enums.ResultCode;
import com.vast.common.web.exception.BusinessException;
import com.vast.file.dto.FileInfoDTO;
import com.vast.file.dto.ObjectMetadata;
import com.vast.file.dto.UploadInitDTO;
import com.vast.file.dto.UploadPartDTO;
import com.vast.file.dto.UploadStatusDTO;
import com.vast.file.entity.FileInfoDO;
import com.vast.file.entity.FileUploadPartDO;
import com.vast.file.entity.FileUploadSessionDO;
import com.vast.file.enums.UploadStatus;
import com.vast.file.mapper.FileInfoMapper;
import com.vast.file.mapper.FileUploadPartMapper;
import com.vast.file.mapper.FileUploadSessionMapper;
import com.vast.file.properties.MinioProperties;
import com.vast.file.service.FileStorageService;
import com.vast.file.service.FileUploadService;
import com.vast.file.support.FileAssembler;
import com.vast.file.support.FileKeys;
import com.vast.file.vo.UploadInitVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * 断点续传服务实现。
 *
 * <p>上传流程：initUpload → 循环 uploadPart（失败后凭 uploadId 重新调用 status 查询已上传分片，
 * 仅上传缺失分片）→ completeUpload。MinIO Java SDK 8.5.13 未暴露 S3 Multipart Upload API，
 * 因此分片先存为独立临时对象，合并时调用 composeObject 由服务端完成 S3 multipart copy。
 */
@Slf4j
@Service
public class FileUploadServiceImpl implements FileUploadService {

    private final FileUploadSessionMapper sessionMapper;
    private final FileUploadPartMapper partMapper;
    private final FileInfoMapper fileInfoMapper;
    private final FileStorageService fileStorageService;
    private final MinioProperties properties;

    public FileUploadServiceImpl(FileUploadSessionMapper sessionMapper, FileUploadPartMapper partMapper,
                                 FileInfoMapper fileInfoMapper, FileStorageService fileStorageService,
                                 MinioProperties properties) {
        this.sessionMapper = sessionMapper;
        this.partMapper = partMapper;
        this.fileInfoMapper = fileInfoMapper;
        this.fileStorageService = fileStorageService;
        this.properties = properties;
    }

    @Override
    public UploadInitDTO initUpload(UploadInitVO vo, Long uploaderId, String uploaderName) {
        long totalSize = vo.getFileSize();
        if (totalSize <= 0 || totalSize > properties.getMaxFileSize()) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(),
                    "文件大小须在 1 字节至 " + properties.getMaxFileSize() + " 字节之间");
        }
        int partCount = properties.calcPartCount(totalSize);
        if (partCount > MinioProperties.MAX_PART_COUNT) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "文件分片数超过 10000，请增大 minio.part-size");
        }
        String fileName = FileKeys.sanitizeFileName(vo.getFileName());
        String contentType = FileKeys.normalizeContentType(vo.getContentType());
        String status = UploadStatus.UPLOADING.name();

        // 同一用户上传同名同大小文件时，复用未过期会话实现自动续传
        LambdaQueryWrapper<FileUploadSessionDO> resumeQuery = new LambdaQueryWrapper<FileUploadSessionDO>()
                .eq(FileUploadSessionDO::getStatus, status)
                .gt(FileUploadSessionDO::getExpireTime, new Date())
                .eq(FileUploadSessionDO::getOriginalName, fileName)
                .eq(FileUploadSessionDO::getTotalSize, totalSize)
                .orderByDesc(FileUploadSessionDO::getCreateTime)
                .last("LIMIT 1");
        if (uploaderId != null) {
            resumeQuery.eq(FileUploadSessionDO::getUploaderId, uploaderId);
        } else {
            resumeQuery.isNull(FileUploadSessionDO::getUploaderId);
        }
        FileUploadSessionDO existing = sessionMapper.selectOne(resumeQuery);
        if (existing != null) {
            return buildInitDTO(existing, resolveUploadedParts(existing), true);
        }

        String uploadId = IdUtils.getUUID();
        long fileId = IdUtils.getSnowflakeId();
        FileUploadSessionDO session = new FileUploadSessionDO();
        session.setUploadId(uploadId);
        session.setFileId(fileId);
        session.setBucket(properties.getBucket());
        session.setObjectKey(FileKeys.buildObjectKey(fileId, fileName));
        session.setTempPrefix("uploads/" + uploadId + "/part-");
        session.setOriginalName(fileName);
        session.setContentType(contentType);
        session.setTotalSize(totalSize);
        session.setPartSize(properties.getPartSize());
        session.setPartCount(partCount);
        session.setStatus(status);
        session.setUploaderId(uploaderId);
        session.setUploaderName(uploaderName);
        session.setExpireTime(new Date(System.currentTimeMillis()
                + properties.getSessionExpireHours() * 3600L * 1000L));
        sessionMapper.insert(session);
        return buildInitDTO(session, Collections.emptyList(), false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UploadPartDTO uploadPart(String uploadId, int partNumber, MultipartFile partFile) {
        FileUploadSessionDO session = getActiveSession(uploadId);
        if (partNumber < 1 || partNumber > session.getPartCount()) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(),
                    "分片序号须在 1 至 " + session.getPartCount() + " 之间");
        }
        if (partFile == null || partFile.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "分片内容不能为空");
        }
        long expectedSize = properties.calcPartSize(session.getTotalSize(), partNumber);
        if (partFile.getSize() != expectedSize) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(),
                    "第 " + partNumber + " 分片大小不匹配，期望 " + expectedSize + " 字节，实际 " + partFile.getSize() + " 字节");
        }

        String partKey = FileKeys.buildPartKey(session.getTempPrefix(), partNumber);
        FileUploadPartDO existing = getPartRecord(uploadId, partNumber);
        ObjectMetadata objectMeta = fileStorageService.statObject(session.getBucket(), partKey);
        if (existing != null && objectMeta != null && objectMeta.getSize() == expectedSize) {
            // 已上传且 MinIO 中对象完好，幂等返回
            return toPartDTO(uploadId, partNumber, expectedSize,
                    objectMeta.getEtag() != null ? objectMeta.getEtag() : existing.getEtag());
        }

        String etag;
        try (InputStream inputStream = partFile.getInputStream()) {
            etag = fileStorageService.putObject(session.getBucket(), partKey,
                    inputStream, expectedSize, session.getContentType());
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR.getCode(), "读取分片内容失败：" + e.getMessage(), e);
        }

        if (existing != null) {
            partMapper.deleteById(existing.getId());
        }
        FileUploadPartDO part = new FileUploadPartDO();
        part.setId(IdUtils.getSnowflakeId());
        part.setUploadId(uploadId);
        part.setPartNumber(partNumber);
        part.setFileSize(expectedSize);
        part.setEtag(etag);
        partMapper.insert(part);
        return toPartDTO(uploadId, partNumber, expectedSize, etag);
    }

    @Override
    public UploadStatusDTO getUploadStatus(String uploadId) {
        FileUploadSessionDO session = getRequiredSession(uploadId);
        List<FileUploadPartDO> parts = resolveUploadedParts(session);
        List<Integer> uploadedParts = parts.stream()
                .map(FileUploadPartDO::getPartNumber)
                .collect(Collectors.toList());

        UploadStatusDTO dto = new UploadStatusDTO();
        dto.setUploadId(uploadId);
        dto.setOriginalName(session.getOriginalName());
        dto.setTotalSize(session.getTotalSize());
        dto.setPartSize(session.getPartSize());
        dto.setPartCount(session.getPartCount());
        dto.setUploadedParts(uploadedParts);
        dto.setUploadedSize(parts.stream().mapToLong(FileUploadPartDO::getFileSize).sum());
        dto.setCompleted(UploadStatus.COMPLETED.name().equals(session.getStatus())
                || uploadedParts.size() == session.getPartCount());
        dto.setStatus(session.getStatus());
        dto.setExpireTime(session.getExpireTime());
        if (UploadStatus.COMPLETED.name().equals(session.getStatus())) {
            dto.setFileId(session.getFileId());
        }
        return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FileInfoDTO completeUpload(String uploadId) {
        FileUploadSessionDO session = getActiveSession(uploadId);
        List<FileUploadPartDO> parts = resolveUploadedParts(session);
        Set<Integer> uploaded = parts.stream()
                .map(FileUploadPartDO::getPartNumber)
                .collect(Collectors.toSet());
        List<Integer> missing = new ArrayList<>();
        for (int i = 1; i <= session.getPartCount(); i++) {
            if (!uploaded.contains(i)) {
                missing.add(i);
            }
        }
        if (!missing.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(),
                    "分片尚未全部上传，缺失分片：" + missing);
        }

        Map<Integer, String> partObjects = new TreeMap<>();
        for (FileUploadPartDO part : parts) {
            partObjects.put(part.getPartNumber(),
                    FileKeys.buildPartKey(session.getTempPrefix(), part.getPartNumber()));
        }
        String etag = fileStorageService.composeObject(session.getBucket(), session.getObjectKey(), partObjects);

        FileInfoDO info = new FileInfoDO();
        info.setId(session.getFileId());
        info.setBucket(session.getBucket());
        info.setObjectKey(session.getObjectKey());
        info.setOriginalName(session.getOriginalName());
        info.setContentType(session.getContentType());
        info.setFileSize(session.getTotalSize());
        info.setEtag(etag);
        info.setUploaderId(session.getUploaderId());
        info.setUploaderName(session.getUploaderName());
        fileInfoMapper.insert(info);

        session.setStatus(UploadStatus.COMPLETED.name());
        sessionMapper.updateById(session);
        deletePartRecords(uploadId);
        removeTempObjects(session.getBucket(), partObjects.values());
        return FileAssembler.toDTO(info);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void abortUpload(String uploadId) {
        FileUploadSessionDO session = getRequiredSession(uploadId);
        if (UploadStatus.COMPLETED.name().equals(session.getStatus())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "上传已完成，无法取消");
        }
        List<FileUploadPartDO> parts = partMapper.selectList(
                new LambdaQueryWrapper<FileUploadPartDO>().eq(FileUploadPartDO::getUploadId, uploadId));
        List<String> objectKeys = parts.stream()
                .map(part -> FileKeys.buildPartKey(session.getTempPrefix(), part.getPartNumber()))
                .collect(Collectors.toList());
        removeTempObjects(session.getBucket(), objectKeys);
        deletePartRecords(uploadId);
        session.setStatus(UploadStatus.ABORTED.name());
        sessionMapper.updateById(session);
    }

    @Override
    public void cleanupExpiredSessions() {
        List<FileUploadSessionDO> expired = sessionMapper.selectList(
                new LambdaQueryWrapper<FileUploadSessionDO>()
                        .eq(FileUploadSessionDO::getStatus, UploadStatus.UPLOADING.name())
                        .lt(FileUploadSessionDO::getExpireTime, new Date()));
        for (FileUploadSessionDO session : expired) {
            try {
                List<FileUploadPartDO> parts = partMapper.selectList(
                        new LambdaQueryWrapper<FileUploadPartDO>()
                                .eq(FileUploadPartDO::getUploadId, session.getUploadId()));
                List<String> objectKeys = parts.stream()
                        .map(part -> FileKeys.buildPartKey(session.getTempPrefix(), part.getPartNumber()))
                        .collect(Collectors.toList());
                removeTempObjects(session.getBucket(), objectKeys);
                deletePartRecords(session.getUploadId());
                session.setStatus(UploadStatus.EXPIRED.name());
                sessionMapper.updateById(session);
                log.info("已清理过期上传会话, uploadId={}, parts={}", session.getUploadId(), objectKeys.size());
            } catch (Exception e) {
                log.warn("清理过期上传会话失败, uploadId={}, error={}", session.getUploadId(), e.getMessage());
            }
        }
    }

    /** 校验数据库分片记录对应的 MinIO 临时对象是否真实存在且大小一致 */
    private List<FileUploadPartDO> resolveUploadedParts(FileUploadSessionDO session) {
        List<FileUploadPartDO> parts = partMapper.selectList(
                new LambdaQueryWrapper<FileUploadPartDO>()
                        .eq(FileUploadPartDO::getUploadId, session.getUploadId())
                        .orderByAsc(FileUploadPartDO::getPartNumber));
        List<FileUploadPartDO> valid = new ArrayList<>();
        List<Long> invalidIds = new ArrayList<>();
        Set<Integer> seen = new HashSet<>();
        for (FileUploadPartDO part : parts) {
            int partNumber = part.getPartNumber();
            long expectedSize = properties.calcPartSize(session.getTotalSize(), partNumber);
            if (partNumber < 1 || partNumber > session.getPartCount()
                    || seen.contains(partNumber)
                    || part.getFileSize() == null || part.getFileSize() != expectedSize) {
                invalidIds.add(part.getId());
                continue;
            }
            ObjectMetadata meta = fileStorageService.statObject(session.getBucket(),
                    FileKeys.buildPartKey(session.getTempPrefix(), partNumber));
            if (meta == null || meta.getSize() != expectedSize) {
                invalidIds.add(part.getId());
                continue;
            }
            if (StringUtils.hasText(meta.getEtag())) {
                part.setEtag(meta.getEtag());
            }
            seen.add(partNumber);
            valid.add(part);
        }
        if (!invalidIds.isEmpty()) {
            partMapper.deleteBatchIds(invalidIds);
        }
        return valid;
    }

    private FileUploadSessionDO getActiveSession(String uploadId) {
        FileUploadSessionDO session = getRequiredSession(uploadId);
        if (!UploadStatus.UPLOADING.name().equals(session.getStatus())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(),
                    "上传会话状态为 " + session.getStatus() + "，不可继续上传");
        }
        if (session.getExpireTime() != null && session.getExpireTime().before(new Date())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "上传会话已过期，请重新初始化上传");
        }
        return session;
    }

    private FileUploadSessionDO getRequiredSession(String uploadId) {
        if (!StringUtils.hasText(uploadId)) {
            throw new BusinessException(ResultCode.PARAM_IS_BLANK.getCode(), "uploadId 不能为空");
        }
        FileUploadSessionDO session = sessionMapper.selectById(uploadId);
        if (session == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND.getCode(), "上传会话不存在");
        }
        return session;
    }

    private FileUploadPartDO getPartRecord(String uploadId, int partNumber) {
        return partMapper.selectOne(new LambdaQueryWrapper<FileUploadPartDO>()
                .eq(FileUploadPartDO::getUploadId, uploadId)
                .eq(FileUploadPartDO::getPartNumber, partNumber)
                .last("LIMIT 1"));
    }

    private void deletePartRecords(String uploadId) {
        partMapper.delete(new LambdaQueryWrapper<FileUploadPartDO>()
                .eq(FileUploadPartDO::getUploadId, uploadId));
    }

    /** 临时分片删除失败不影响主流程，仅告警，由后续清理任务兜底 */
    private void removeTempObjects(String bucket, Iterable<String> objectKeys) {
        try {
            fileStorageService.removeObjects(bucket, toList(objectKeys));
        } catch (Exception e) {
            log.warn("清理临时分片对象失败, bucket={}", bucket, e);
        }
    }

    private List<String> toList(Iterable<String> iterable) {
        List<String> list = new ArrayList<>();
        iterable.forEach(list::add);
        return list;
    }

    private UploadInitDTO buildInitDTO(FileUploadSessionDO session, List<FileUploadPartDO> parts, boolean resumed) {
        UploadInitDTO dto = new UploadInitDTO();
        dto.setUploadId(session.getUploadId());
        dto.setFileId(session.getFileId());
        dto.setPartSize(session.getPartSize());
        dto.setPartCount(session.getPartCount());
        dto.setUploadedParts(parts.stream()
                .map(FileUploadPartDO::getPartNumber)
                .collect(Collectors.toList()));
        dto.setExpireTime(session.getExpireTime());
        dto.setResumed(resumed);
        return dto;
    }

    private UploadPartDTO toPartDTO(String uploadId, int partNumber, long partSize, String etag) {
        UploadPartDTO dto = new UploadPartDTO();
        dto.setUploadId(uploadId);
        dto.setPartNumber(partNumber);
        dto.setPartSize(partSize);
        dto.setEtag(etag);
        dto.setUploaded(true);
        return dto;
    }
}
