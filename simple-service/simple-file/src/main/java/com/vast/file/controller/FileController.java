package com.vast.file.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vast.common.web.annotation.DisableRequestLog;
import com.vast.common.web.annotation.OperationLog;
import com.vast.common.web.annotation.RequirePermission;
import com.vast.common.web.result.Result;
import com.vast.common.web.result.ResultWrapper;
import com.vast.file.dto.DownloadResult;
import com.vast.file.dto.FileInfoDTO;
import com.vast.file.dto.UploadInitDTO;
import com.vast.file.dto.UploadPartDTO;
import com.vast.file.dto.UploadStatusDTO;
import com.vast.file.service.FileService;
import com.vast.file.service.FileUploadService;
import com.vast.file.support.FileAssembler;
import com.vast.file.vo.UploadInitVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 文件服务 HTTP 接口：单次上传、断点续传、Range 下载与文件管理。
 */
@Tag(name = "文件管理")
@RestController
@RequestMapping("/file")
public class FileController {

    private static final String DEFAULT_CONTENT_TYPE = "application/octet-stream";

    @Autowired
    private FileService fileService;
    @Autowired
    private FileUploadService fileUploadService;

    @Operation(summary = "单次上传文件（小文件直传）")
    @RequirePermission("file:file:upload")
    @OperationLog(module = "文件管理", action = "上传文件")
    @PostMapping("/upload")
    public Result<FileInfoDTO> upload(@RequestParam("file") MultipartFile file) {
        return ResultWrapper.success(fileService.upload(file));
    }

    @Operation(summary = "初始化断点续传", description = "同名同大小且未过期的会话会自动复用并返回已上传分片")
    @RequirePermission("file:file:upload")
    @PostMapping("/upload/init")
    public Result<UploadInitDTO> initUpload(@RequestBody @Valid UploadInitVO vo) {
        return ResultWrapper.success(fileUploadService.initUpload(vo,
                FileAssembler.currentUserId(), FileAssembler.currentUserName()));
    }

    @Operation(summary = "上传单个分片", description = "分片序号从 1 开始，重复上传同一分片时幂等覆盖")
    @RequirePermission("file:file:upload")
    @PostMapping("/upload/part")
    public Result<UploadPartDTO> uploadPart(@RequestParam String uploadId,
                                            @RequestParam int partNumber,
                                            @RequestParam("file") MultipartFile file) {
        return ResultWrapper.success(fileUploadService.uploadPart(uploadId, partNumber, file));
    }

    @Operation(summary = "查询断点续传进度", description = "返回已上传分片序号，客户端据此仅补传缺失分片")
    @RequirePermission("file:file:upload")
    @GetMapping("/upload/status")
    public Result<UploadStatusDTO> uploadStatus(@RequestParam String uploadId) {
        return ResultWrapper.success(fileUploadService.getUploadStatus(uploadId));
    }

    @Operation(summary = "完成断点续传", description = "校验并合并全部分片，生成文件元数据")
    @RequirePermission("file:file:upload")
    @OperationLog(module = "文件管理", action = "合并上传文件")
    @PostMapping("/upload/complete")
    public Result<FileInfoDTO> completeUpload(@RequestParam String uploadId) {
        return ResultWrapper.success(fileUploadService.completeUpload(uploadId));
    }

    @Operation(summary = "取消断点续传并清理临时分片")
    @RequirePermission("file:file:upload")
    @OperationLog(module = "文件管理", action = "取消上传")
    @PostMapping("/upload/abort")
    public Result<Void> abortUpload(@RequestParam String uploadId) {
        fileUploadService.abortUpload(uploadId);
        return ResultWrapper.success();
    }

    @Operation(summary = "下载文件", description = "支持 HTTP Range 头实现断点下载，例如 bytes=1024-")
    @RequirePermission("file:file:download")
    @DisableRequestLog
    @GetMapping("/download/{fileId}")
    public ResponseEntity<InputStreamResource> download(
            @PathVariable Long fileId,
            @RequestHeader(value = HttpHeaders.RANGE, required = false) String rangeHeader) {
        DownloadResult result = fileService.prepareDownload(fileId, rangeHeader);
        if (!result.isValidRange()) {
            return ResponseEntity.status(HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE)
                    .header(HttpHeaders.CONTENT_RANGE, "bytes */" + result.getTotalSize())
                    .build();
        }
        boolean partial = result.getStart() > 0 || result.getEnd() < result.getTotalSize() - 1;
        MediaType mediaType;
        try {
            mediaType = MediaType.parseMediaType(result.getContentType());
        } catch (Exception e) {
            mediaType = MediaType.parseMediaType(DEFAULT_CONTENT_TYPE);
        }
        ResponseEntity.BodyBuilder builder = ResponseEntity.status(
                        partial ? HttpStatus.PARTIAL_CONTENT : HttpStatus.OK)
                .contentType(mediaType)
                .contentLength(result.getContentLength())
                .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                .header(HttpHeaders.CONTENT_DISPOSITION, buildContentDisposition(result.getOriginalName()))
                .header(HttpHeaders.CACHE_CONTROL, "no-cache");
        if (partial) {
            builder.header(HttpHeaders.CONTENT_RANGE,
                    "bytes " + result.getStart() + "-" + result.getEnd() + "/" + result.getTotalSize());
        }
        return builder.body(new InputStreamResource(result.getStream()));
    }

    @Operation(summary = "查询文件元数据")
    @RequirePermission("file:file:list")
    @GetMapping("/info/{fileId}")
    public Result<FileInfoDTO> info(@PathVariable Long fileId) {
        return ResultWrapper.success(fileService.getInfo(fileId));
    }

    @Operation(summary = "分页查询文件列表")
    @RequirePermission("file:file:list")
    @GetMapping("/list")
    public Page<FileInfoDTO> list(@RequestParam(required = false) String keyword,
                                  @RequestParam(defaultValue = "1") long page,
                                  @RequestParam(defaultValue = "10") long size) {
        return fileService.page(keyword, page, size);
    }

    @Operation(summary = "获取临时下载预签名 URL")
    @RequirePermission("file:file:download")
    @GetMapping("/presignUrl")
    public Result<String> presignUrl(@RequestParam Long fileId) {
        String presignedUrl =fileService.getPresignedDownloadUrl(fileId);
        return ResultWrapper.success("获取成功",presignedUrl);
    }

    @Operation(summary = "删除文件")
    @RequirePermission("file:file:remove")
    @OperationLog(module = "文件管理", action = "删除文件")
    @DeleteMapping("/delete")
    public Result<Void> delete(@RequestParam Long fileId) {
        fileService.delete(fileId);
        return ResultWrapper.success();
    }

    private String buildContentDisposition(String fileName) {
        String safeName = fileName == null ? "file" : fileName.replace("\"", "_");
        String asciiName = safeName.replaceAll("[^\\x20-\\x7E]", "_");
        try {
            String encoded = URLEncoder.encode(safeName, StandardCharsets.UTF_8.name()).replace("+", "%20");
            return "attachment; filename=\"" + asciiName + "\"; filename*=UTF-8''" + encoded;
        } catch (UnsupportedEncodingException e) {
            return "attachment; filename=\"" + asciiName + "\"";
        }
    }
}
