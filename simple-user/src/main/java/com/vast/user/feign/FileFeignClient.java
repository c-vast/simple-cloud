package com.vast.user.feign;

import com.vast.common.constant.HeaderConstants;
import com.vast.common.web.result.Result;
import com.vast.user.dto.FileInfoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

/**
 * 调用 simple-file 内部接口上传、读取与清理用户头像文件。
 *
 * <p>内部调用由 {@code InternalCallFeignInterceptor} 自动携带 {@code X-Internal-Call} 头，
 * 网关会剥离外部请求伪造的同名头，避免绕过文件服务的调用方校验。
 */
@FeignClient(name = "simple-file", contextId = "userFileClient", path = "/file/internal")
public interface FileFeignClient {

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Result<FileInfoDTO> upload(@RequestPart("file") MultipartFile file,
                               @RequestHeader(value = HeaderConstants.USER_ID, required = false) String userId,
                               @RequestHeader(value = HeaderConstants.USERNAME, required = false) String username);

    @GetMapping("/download/{fileId}")
    ResponseEntity<byte[]> download(@PathVariable("fileId") Long fileId);

    @DeleteMapping("/delete")
    Result<Void> delete(@RequestParam("fileId") Long fileId);
}
