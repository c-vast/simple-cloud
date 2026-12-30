package com.vast.notice.controller;

import com.vast.common.annotation.valid.InsertValid;
import com.vast.common.constant.HeaderConstants;
import com.vast.common.web.annotation.DisableOperationLog;
import com.vast.common.web.enums.ResultCode;
import com.vast.common.web.exception.BusinessException;
import com.vast.common.web.result.Result;
import com.vast.common.web.result.ResultWrapper;
import com.vast.notice.service.NoticeRegistrationService;
import com.vast.notice.vo.RegistrationMessageVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

/**
 * 注册成功消息推送内部接口（供 simple-user 创建用户成功后调用）。
 */
@Tag(name = "注册成功通知")
@RestController
@RequestMapping("/notice")
public class NoticeRegistrationController {

    @Autowired
    private NoticeRegistrationService registrationService;

    @Operation(summary = "推送注册成功邮件或短信（内部服务调用）")
    @DisableOperationLog
    @PostMapping("/sendRegistrationMessage")
    public Result<Void> sendRegistrationMessage(@RequestBody @Validated(InsertValid.class) RegistrationMessageVO vo,
                                                HttpServletRequest request) {
        if (!Boolean.parseBoolean(request.getHeader(HeaderConstants.INTERNAL_CALL))) {
            throw new BusinessException(ResultCode.NO_PERMISSION.getCode(), "仅允许内部服务调用");
        }
        registrationService.sendRegistrationMessage(vo);
        return ResultWrapper.success();
    }
}
