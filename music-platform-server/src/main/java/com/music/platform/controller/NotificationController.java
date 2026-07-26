package com.music.platform.controller;

import com.music.platform.common.result.R;
import com.music.platform.common.utils.UserContext;
import com.music.platform.entity.Notification;
import com.music.platform.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public R<List<Notification>> getNotifications(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(notificationService.getUserNotifications(UserContext.getCurrentUserId(), pageNum, pageSize));
    }

    @GetMapping("/unread-count")
    public R<Integer> getUnreadCount() {
        return R.ok(notificationService.getUnreadCount(UserContext.getCurrentUserId()));
    }

    @PostMapping("/read-all")
    public R<Void> markAllAsRead() {
        notificationService.markAllAsRead(UserContext.getCurrentUserId());
        return R.ok();
    }
}
