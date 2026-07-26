package com.music.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.platform.entity.Notification;
import java.util.List;

public interface NotificationService extends IService<Notification> {
    void createNotification(Long userId, int type, Long fromUserId, Long targetId, String content);
    List<Notification> getUserNotifications(Long userId, int pageNum, int pageSize);
    int getUnreadCount(Long userId);
    void markAllAsRead(Long userId);
}
