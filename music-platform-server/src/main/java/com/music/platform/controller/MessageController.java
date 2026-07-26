package com.music.platform.controller;

import com.music.platform.common.result.R;
import com.music.platform.common.utils.UserContext;
import com.music.platform.entity.PrivateMessage;
import com.music.platform.service.MessageService;
import com.music.platform.vo.ChatVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @PostMapping("/send")
    public R<Void> sendMessage(@RequestParam Long receiverId, @RequestParam String content) {
        messageService.sendMessage(UserContext.getCurrentUserId(), receiverId, content);
        return R.ok();
    }

    @GetMapping("/chats")
    public R<List<ChatVO>> getChatList() {
        return R.ok(messageService.getChatList(UserContext.getCurrentUserId()));
    }

    @GetMapping("/chat/{friendId}")
    public R<List<PrivateMessage>> getChatMessages(
            @PathVariable Long friendId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "50") int pageSize) {
        messageService.markAsRead(UserContext.getCurrentUserId(), friendId);
        return R.ok(messageService.getChatMessages(UserContext.getCurrentUserId(), friendId, pageNum, pageSize));
    }

    @GetMapping("/unread-count")
    public R<Integer> getUnreadCount() {
        return R.ok(messageService.getUnreadCount(UserContext.getCurrentUserId()));
    }
}
