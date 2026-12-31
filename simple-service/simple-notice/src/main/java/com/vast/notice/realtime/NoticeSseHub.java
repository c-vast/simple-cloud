package com.vast.notice.realtime;

import com.vast.notice.dto.NoticeRealtimeEventDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * 维护当前实例的 SSE 长连接，并向匹配用户即时下发公告事件。
 */
@Slf4j
@Component
public class NoticeSseHub {

    private final Map<Long, Set<SseEmitter>> userEmitters = new ConcurrentHashMap<>();

    /**
     * 为指定用户建立 SSE 连接（支持同账号多端同时在线）。
     */
    public SseEmitter subscribe(Long userId) {
        SseEmitter emitter = new SseEmitter(0L);
        Set<SseEmitter> emitters = userEmitters.computeIfAbsent(userId, key -> new CopyOnWriteArraySet<>());
        emitters.add(emitter);
        Runnable cleanup = () -> remove(userId, emitter);
        emitter.onCompletion(cleanup);
        emitter.onTimeout(cleanup);
        emitter.onError(ex -> cleanup.run());
        try {
            emitter.send(SseEmitter.event().name("CONNECTED").data("connected"));
        } catch (IOException | IllegalStateException e) {
            cleanup.run();
        }
        return emitter;
    }

    @EventListener(NoticeRealtimeEventDTO.class)
    public void push(NoticeRealtimeEventDTO event) {
        if (event == null) {
            return;
        }
        Map<Long, Set<SseEmitter>> targets = event.getUserId() == null
                ? userEmitters
                : Collections.singletonMap(event.getUserId(), userEmitters.get(event.getUserId()));
        targets.forEach((userId, emitters) -> {
            if (emitters == null || emitters.isEmpty()) {
                return;
            }
            for (SseEmitter emitter : emitters) {
                try {
                    emitter.send(SseEmitter.event().name(event.getEventType()).data(event));
                } catch (IOException | IllegalStateException e) {
                    remove(userId, emitter);
                }
            }
        });
    }

    /** 心跳保活并清理已断开的连接。 */
    @Scheduled(fixedDelayString = "${notice.push.sse.heartbeat-ms:30000}")
    public void heartbeat() {
        userEmitters.forEach((userId, emitters) -> {
            for (SseEmitter emitter : emitters) {
                try {
                    emitter.send(SseEmitter.event().comment("heartbeat"));
                } catch (IOException | IllegalStateException e) {
                    remove(userId, emitter);
                }
            }
        });
    }

    public int onlineCount() {
        return userEmitters.values().stream().mapToInt(Set::size).sum();
    }

    private void remove(Long userId, SseEmitter emitter) {
        Set<SseEmitter> emitters = userEmitters.get(userId);
        if (emitters != null) {
            emitters.remove(emitter);
            if (emitters.isEmpty()) {
                userEmitters.remove(userId, emitters);
            }
        }
        try {
            emitter.complete();
        } catch (IllegalStateException ignored) {
            // 已结束的连接无需再次 complete
        }
    }
}
