package com.vast.notice.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vast.common.web.context.BaseContextHandler;
import com.vast.common.web.enums.ResultCode;
import com.vast.common.web.exception.BusinessException;
import com.vast.common.web.result.Result;
import com.vast.common.web.result.ResultWrapper;
import com.vast.common.web.util.I18nUtils;
import com.vast.notice.dto.NoticeMyItemDTO;
import com.vast.notice.dto.NoticeSubscriptionDTO;
import com.vast.notice.realtime.NoticeSseHub;
import com.vast.notice.service.NoticeReceiptService;
import com.vast.notice.service.NoticeSubscriptionService;
import com.vast.notice.vo.NoticeMyQueryVO;
import com.vast.notice.vo.NoticeSubscriptionBatchVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

/**
 * 用户端我的公告、已读状态、订阅偏好与即时推送流接口。
 */
@Tag(name = "我的通知公告")
@RestController
@RequestMapping("/notice/my")
public class NoticeMyController {

    @Autowired
    private NoticeReceiptService noticeReceiptService;
    @Autowired
    private NoticeSubscriptionService noticeSubscriptionService;
    @Autowired
    private NoticeSseHub noticeSseHub;

    @Operation(summary = "分页查询我的公告", description = "history=true 可检索包含已过期的历史公告")
    @GetMapping("/list")
    public Page<NoticeMyItemDTO> list(NoticeMyQueryVO queryVO) {
        return noticeReceiptService.pageMyNotices(currentUserId(), queryVO);
    }

    @Operation(summary = "查询当前有效公告未读数")
    @GetMapping("/unreadCount")
    public Result<Long> unreadCount() {
        return ResultWrapper.success(noticeReceiptService.unreadCount(currentUserId()));
    }

    @Operation(summary = "标记公告已读")
    @PostMapping("/read")
    public Result<Void> read(@RequestParam Long announcementId) {
        noticeReceiptService.markRead(currentUserId(), announcementId);
        return ResultWrapper.success(I18nUtils.msg("notice.read.success"));
    }

    @Operation(summary = "标记全部有效公告已读")
    @PostMapping("/readAll")
    public Result<Integer> readAll() {
        return ResultWrapper.success(noticeReceiptService.markAllRead(currentUserId()));
    }

    @Operation(summary = "建立 SSE 实时推送连接（公告发布后第一时间推送）")
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        return noticeSseHub.subscribe(currentUserId());
    }

    @Operation(summary = "查询我的通知订阅偏好")
    @GetMapping("/subscriptions")
    public List<NoticeSubscriptionDTO> subscriptions() {
        return noticeSubscriptionService.listMySubscriptions(currentUserId());
    }

    @Operation(summary = "保存我的通知订阅偏好")
    @PostMapping("/subscriptions")
    public Result<Void> saveSubscriptions(@RequestBody @Validated NoticeSubscriptionBatchVO batchVO) {
        noticeSubscriptionService.saveSubscriptions(currentUserId(), batchVO.getItems());
        return ResultWrapper.success(I18nUtils.msg("notice.subscription.success"));
    }

    private Long currentUserId() {
        Object value = BaseContextHandler.get(BaseContextHandler.KEY_CURRENT_USER_ID);
        if (value == null) {
            throw new BusinessException(ResultCode.USER_NOT_LOG_IN);
        }
        try {
            return Long.valueOf(String.valueOf(value));
        } catch (NumberFormatException e) {
            throw new BusinessException(ResultCode.USER_NOT_LOG_IN);
        }
    }
}
