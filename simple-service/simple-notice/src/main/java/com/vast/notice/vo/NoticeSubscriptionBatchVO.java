package com.vast.notice.vo;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 批量保存用户订阅偏好请求。
 */
@Data
public class NoticeSubscriptionBatchVO {

    @Valid
    @NotEmpty(message = "{validation.notice.subscription.empty}")
    private List<NoticeSubscriptionVO> items;
}
