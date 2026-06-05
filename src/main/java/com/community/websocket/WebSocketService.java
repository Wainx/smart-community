package com.community.websocket;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * WebSocket 服务
 * <p>
 * 封装通知发送逻辑
 *
 * @author community
 */
@Slf4j
@Service
public class WebSocketService {

    private final NotificationWebSocketHandler webSocketHandler;

    public WebSocketService(NotificationWebSocketHandler webSocketHandler) {
        this.webSocketHandler = webSocketHandler;
    }

    /**
     * 发送报修工单通知
     *
     * @param userId  目标用户ID
     * @param type    通知类型
     * @param title   通知标题
     * @param content 通知内容
     */
    public void sendRepairNotification(Long userId, String type, String title, String content) {
        Notification notification = new Notification();
        notification.setType(type);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setTime(LocalDateTime.now());

        webSocketHandler.sendToUser(userId, notification);
        log.debug("发送报修通知: userId={}, type={}", userId, type);
    }

    /**
     * 发送公告通知
     *
     * @param userId  目标用户ID
     * @param title   公告标题
     * @param content 公告内容
     */
    public void sendAnnouncementNotification(Long userId, String title, String content) {
        Notification notification = new Notification();
        notification.setType("ANNOUNCEMENT");
        notification.setTitle(title);
        notification.setContent(content);
        notification.setTime(LocalDateTime.now());

        webSocketHandler.sendToUser(userId, notification);
        log.debug("发送公告通知: userId={}", userId);
    }

    /**
     * 广播公告
     *
     * @param title   公告标题
     * @param content 公告内容
     */
    public void broadcastAnnouncement(String title, String content) {
        Notification notification = new Notification();
        notification.setType("ANNOUNCEMENT");
        notification.setTitle(title);
        notification.setContent(content);
        notification.setTime(LocalDateTime.now());

        webSocketHandler.broadcast(notification);
        log.debug("广播公告: {}", title);
    }

    /**
     * 获取在线用户数
     */
    public int getOnlineCount() {
        return webSocketHandler.getOnlineCount();
    }

    /**
     * 通知实体类
     */
    @Data
    public static class Notification {
        /**
         * 通知类型：REPAIR/ANNOUNCEMENT/SYSTEM
         */
        private String type;

        /**
         * 通知标题
         */
        private String title;

        /**
         * 通知内容
         */
        private String content;

        /**
         * 通知时间
         */
        private LocalDateTime time;
    }
}
