package com.vast.notice.schedule;

import com.vast.notice.service.NoticeAnnouncementService;
import com.vast.notice.service.NoticePushService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 通知公告定时任务：定时发布、有效期到期与推送失败重试。
 */
@Slf4j
@Component
public class NoticeScheduleTasks {

    @Autowired
    private NoticeAnnouncementService announcementService;
    @Autowired
    private NoticePushService pushService;

    @Scheduled(cron = "${notice.publish.schedule-cron:0 */1 * * * ?}")
    public void activateScheduled() {
        try {
            int count = announcementService.activateScheduled();
            if (count > 0) {
                log.info("定时发布公告 {} 条", count);
            }
        } catch (Exception e) {
            log.error("定时发布公告任务异常", e);
        }
    }

    @Scheduled(cron = "${notice.expire.cron:0 */1 * * * ?}")
    public void expirePublished() {
        try {
            int count = announcementService.expirePublished();
            if (count > 0) {
                log.info("标记过期公告 {} 条", count);
            }
        } catch (Exception e) {
            log.error("公告到期处理任务异常", e);
        }
    }

    @Scheduled(cron = "${notice.push.retry.cron:0/30 * * * * ?}")
    public void retryFailedPushes() {
        try {
            int count = pushService.retryFailedPushes();
            if (count > 0) {
                log.info("重试公告失败推送 {} 条", count);
            }
        } catch (Exception e) {
            log.error("公告推送重试任务异常", e);
        }
    }
}
