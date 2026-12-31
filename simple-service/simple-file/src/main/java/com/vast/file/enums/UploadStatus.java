package com.vast.file.enums;

/**
 * 断点续传上传会话状态。
 */
public enum UploadStatus {

    /** 上传中 */
    UPLOADING,
    /** 已完成合并 */
    COMPLETED,
    /** 已主动取消 */
    ABORTED,
    /** 已超时清理 */
    EXPIRED
}
