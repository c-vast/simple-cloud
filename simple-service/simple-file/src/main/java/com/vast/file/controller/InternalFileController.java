package com.vast.file.controller;

import cn.hutool.core.io.IoUtil;
import com.vast.common.constant.HeaderConstants;
import com.vast.common.web.annotation.DisableOperationLog;
import com.vast.common.web.annotation.DisableRequestLog;
import com.vast.common.web.enums.ResultCode;
import com.vast.common.web.exception.BusinessException;
import com.vast.common.web.result.Result;
import com.vast.common.web.result.ResultWrapper;
import com.vast.common.web.util.I18nUtils;
import com.vast.file.dto.DownloadResult;
import com.vast.file.dto.FileInfoDTO;
import com.vast.file.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.InputStream;

/**
 * 文件服务内部调用接口，供其他微服务通过 OpenFeign 上传、读取与删除文件。
 *
 * <p>网关的 {@code StripInternalCallHeaderFilter} 会剥离外部请求携带的 {@code X-Internal-Call} 头，
 * 因此本组接口仅允许经 Feign 发起的服务间调用（{@code InternalCallFeignInterceptor} 自动打标）。
 */
@Tag(name = "文件内部服务")
@RestController
@RequestMapping("/file/internal")
public class InternalFileController {

    private static final String DEFAULT_CONTENT_TYPE = "application/octet-stream";

    @Autowired
    private FileService fileService;

    @Operation(summary = "内部上传文件（返回文件元数据）")
    @DisableOperationLog
    @PostMapping("/upload")
    public Result<FileInfoDTO> upload(@RequestParam("file") MultipartFile file,
                                      HttpServletRequest request) {
        assertInternalCall(request);
        return ResultWrapper.success(fileService.upload(file));
    }

    @Operation(summary = "内部下载文件（返回文件字节内容）")
    @DisableOperationLog
    @DisableRequestLog
    @GetMapping("/download/{fileId}")
    public ResponseEntity<byte[]> download(@PathVariable Long fileId, HttpServletRequest request) {
        assertInternalCall(request);
        DownloadResult result = fileService.prepareDownload(fileId, null);
        byte[] bytes;
        try (InputStream stream = result.getStream()) {
            bytes = IoUtil.readBytes(stream, false);
        } catch (IOException e) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR.getCode(), "读取文件失败：" + e.getMessage(), e);
        }
        MediaType mediaType;
        try {
            mediaType = MediaType.parseMediaType(result.getContentType());
        } catch (Exception e) {
            mediaType = MediaType.parseMediaType(DEFAULT_CONTENT_TYPE);
        }
        return ResponseEntity.ok()
                .contentType(mediaType)
                .contentLength(bytes.length)
                .header(HttpHeaders.CACHE_CONTROL, "no-cache")
                .body(bytes);
    }

    @Operation(summary = "内部删除文件")
    @DisableOperationLog
    @DeleteMapping("/delete")
    public Result<Void> delete(@RequestParam Long fileId, HttpServletRequest request) {
        assertInternalCall(request);
        fileService.delete(fileId);
        return ResultWrapper.success();
    }

    private void assertInternalCall(HttpServletRequest request) {
        if (!Boolean.parseBoolean(request.getHeader(HeaderConstants.INTERNAL_CALL))) {
            throw new BusinessException(ResultCode.NO_PERMISSION.getCode(),
                    I18nUtils.msg("common.internal.call.only"));
        }
    }
}
