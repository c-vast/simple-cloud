package com.vast.notice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 单个渠道的一次推送结果。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NoticeChannelResult implements Serializable {

    private boolean success;
    private String error;

    public static NoticeChannelResult ok() {
        return new NoticeChannelResult(true, null);
    }

    public static NoticeChannelResult fail(String error) {
        return new NoticeChannelResult(false, error);
    }
}
