package com.music.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.platform.entity.Notification;
import com.music.platform.entity.User;
import com.music.platform.mapper.NotificationMapper;
import com.music.platform.mapper.UserMapper;
import com.music.platform.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification> implements NotificationService {

    private final UserMapper userMapper;

    @Override
    public void createNotification(Long userId, int type, Long fromUserId, Long targetId, String content) {
        Notification n = new Notification();
        n.setUserId(userId);
        n.setType(type);
        n.setFromUserId(fromUserId);
        n.setTargetId(targetId);
        n.setContent(content);
        save(n);
    }

    @Override
    public List<Notification> getUserNotifications(Long userId, int pageNum, int pageSize) {
        Page<Notification> page = page(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<Notification>()
                        .eq(Notification::getUserId, userId)
                        .orderByDesc(Notification::getCreatedAt));
        page.getRecords().forEach(n -> {
            if (n.getFromUserId() != null) {
                User u = userMapper.selectById(n.getFromUserId());
                if (u != null) {
                    n.setFromUserName(u.getNickname());
                    n.setFromUserAvatar(u.getAvatar());
                }
            }
        });
        return page.getRecords();
    }

    @Override
    public int getUnreadCount(Long userId) {
        return (int) count(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId).eq(Notification::getIsRead, 0));
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        List<Notification> unread = list(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId).eq(Notification::getIsRead, 0));
        for (Notification n : unread) {
            n.setIsRead(1);
            updateById(n);
        }
    }
}
