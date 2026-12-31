package com.vast.notice.service;

import com.vast.notice.dto.NoticeSubscriptionDTO;
import com.vast.notice.enums.NoticeChannel;
import com.vast.notice.vo.NoticeSubscriptionVO;

import java.util.List;

/**
 * 用户通知订阅偏好服务。
 */
public interface NoticeSubscriptionService {

    /** 查询当前用户的全部分类订阅偏好（含全局默认项） */
    List<NoticeSubscriptionDTO> listMySubscriptions(Long userId);

    /** 保存/更新一个或多个分类的订阅偏好 */
    void saveSubscriptions(Long userId, List<NoticeSubscriptionVO> items);

    /** 解析用户在指定分类下的有效偏好 */
    NoticeSubscriptionDTO resolvePreference(Long userId, String category);

    /** 判断某渠道是否允许用户接收指定分类公告 */
    boolean isChannelAllowed(Long userId, String category, NoticeChannel channel);
}
