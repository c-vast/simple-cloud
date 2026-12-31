package com.vast.notice.service;

import com.vast.notice.vo.RegistrationMessageVO;

/**
 * 用户注册成功消息推送：优先邮件，不可用时回退短信。
 */
public interface NoticeRegistrationService {

    /**
     * 向新创建的用户推送注册成功消息；渠道不可用时仅记录日志，不抛出异常。
     *
     * @param message 新用户联系信息
     */
    void sendRegistrationMessage(RegistrationMessageVO message);
}
