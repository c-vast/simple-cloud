package com.vast.file.dto;

import lombok.Data;

import java.io.InputStream;

/**
 * 文件下载结果（供 Controller 构造 HTTP Range 响应）。
 */
@Data
public class DownloadResult {

    private boolean validRange = true;
    private InputStream stream;
    private long totalSize;
    private long start;
    private long end;
    private long contentLength;
    private String contentType;
    private String originalName;
    private String etag;

    public static DownloadResult invalidRange(long totalSize) {
        DownloadResult result = new DownloadResult();
        result.setValidRange(false);
        result.setTotalSize(totalSize);
        return result;
    }
}
