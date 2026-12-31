package com.vast.notice.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vast.common.annotation.valid.InsertValid;
import com.vast.common.annotation.valid.UpdateValid;
import com.vast.common.web.annotation.OperationLog;
import com.vast.common.web.annotation.RequirePermission;
import com.vast.common.web.result.Result;
import com.vast.common.web.result.ResultWrapper;
import com.vast.notice.dto.NoticeAnnouncementDTO;
import com.vast.notice.dto.NoticeStatsDTO;
import com.vast.notice.service.NoticeAnnouncementService;
import com.vast.notice.vo.NoticeQueryVO;
import com.vast.notice.vo.NoticeSaveVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端通知公告接口。
 */
@Tag(name = "通知公告管理")
@RestController
@RequestMapping("/notice")
public class NoticeAnnouncementController {

    @Autowired
    private NoticeAnnouncementService noticeAnnouncementService;

    @Operation(summary = "新增公告（草稿）")
    @RequirePermission("notice:announcement:save")
    @OperationLog(module = "通知公告", action = "新增公告")
    @PostMapping("/create")
    public Result<Long> create(@RequestBody @Validated(InsertValid.class) NoticeSaveVO vo) {
        return ResultWrapper.success(noticeAnnouncementService.create(vo));
    }

    @Operation(summary = "编辑公告（仅草稿）")
    @RequirePermission("notice:announcement:update")
    @OperationLog(module = "通知公告", action = "编辑公告")
    @PostMapping("/update")
    public Result<Void> update(@RequestBody @Validated(UpdateValid.class) NoticeSaveVO vo) {
        noticeAnnouncementService.update(vo);
        return ResultWrapper.success();
    }

    @Operation(summary = "删除公告")
    @RequirePermission("notice:announcement:remove")
    @OperationLog(module = "通知公告", action = "删除公告")
    @DeleteMapping("/remove")
    public Result<Void> remove(@RequestParam Long id) {
        noticeAnnouncementService.remove(id);
        return ResultWrapper.success();
    }

    @Operation(summary = "发布公告（生效开始时间在未来时自动设为定时发布）")
    @RequirePermission("notice:announcement:publish")
    @OperationLog(module = "通知公告", action = "发布公告")
    @PostMapping("/publish")
    public Result<String> publish(@RequestParam Long id) {
        return ResultWrapper.success(noticeAnnouncementService.publish(id));
    }

    @Operation(summary = "撤回公告")
    @RequirePermission("notice:announcement:revoke")
    @OperationLog(module = "通知公告", action = "撤回公告")
    @PostMapping("/revoke")
    public Result<Void> revoke(@RequestParam Long id) {
        noticeAnnouncementService.revoke(id);
        return ResultWrapper.success();
    }

    @Operation(summary = "按ID查询公告")
    @RequirePermission("notice:announcement:list")
    @GetMapping("/getById")
    public NoticeAnnouncementDTO getById(@RequestParam Long id) {
        return noticeAnnouncementService.getById(id);
    }

    @Operation(summary = "分页检索历史公告", description = "支持标题/正文关键词、分类、优先级、状态、范围、发布时间组合筛选")
    @RequirePermission("notice:announcement:list")
    @GetMapping("/list")
    public Page<NoticeAnnouncementDTO> list(NoticeQueryVO queryVO) {
        return noticeAnnouncementService.page(queryVO);
    }

    @Operation(summary = "查询公告送达、已读与推送统计")
    @RequirePermission("notice:announcement:list")
    @GetMapping("/stats")
    public NoticeStatsDTO stats(@RequestParam Long id) {
        return noticeAnnouncementService.stats(id);
    }

    @Operation(summary = "手动重试推送失败记录", description = "announcementId 与 receiptId 均为空时重试全部失败记录")
    @RequirePermission("notice:announcement:retry")
    @OperationLog(module = "通知公告", action = "重试推送")
    @PostMapping("/retryPush")
    public Result<Integer> retryPush(@RequestParam(required = false) Long announcementId,
                                     @RequestParam(required = false) Long receiptId) {
        return ResultWrapper.success(noticeAnnouncementService.retryPush(announcementId, receiptId));
    }
}
