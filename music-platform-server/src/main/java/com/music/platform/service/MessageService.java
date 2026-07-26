package com.music.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.platform.entity.PrivateMessage;
import com.music.platform.vo.ChatVO;
import java.util.List;

public interface MessageService extends IService<PrivateMessage> {
    void sendMessage(Long senderId, Long receiverId, String content);
    List<ChatVO> getChatList(Long userId);
    List<PrivateMessage> getChatMessages(Long userId, Long friendId, int pageNum, int pageSize);
    int getUnreadCount(Long userId);
    void markAsRead(Long userId, Long friendId);
}
