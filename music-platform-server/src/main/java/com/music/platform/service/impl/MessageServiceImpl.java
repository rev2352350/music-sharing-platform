package com.music.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.platform.entity.Notification;
import com.music.platform.entity.PrivateMessage;
import com.music.platform.entity.User;
import com.music.platform.mapper.NotificationMapper;
import com.music.platform.mapper.PrivateMessageMapper;
import com.music.platform.mapper.UserMapper;
import com.music.platform.service.MessageService;
import com.music.platform.vo.ChatVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl extends ServiceImpl<PrivateMessageMapper, PrivateMessage> implements MessageService {

    private final UserMapper userMapper;
    private final NotificationMapper notificationMapper;

    @Override
    @Transactional
    public void sendMessage(Long senderId, Long receiverId, String content) {
        PrivateMessage msg = new PrivateMessage();
        msg.setSenderId(senderId);
        msg.setReceiverId(receiverId);
        msg.setContent(content);
        msg.setIsRead(0);
        save(msg);

        Notification n = new Notification();
        n.setUserId(receiverId);
        n.setType(4);
        n.setFromUserId(senderId);
        n.setTargetId(msg.getId());
        User u = userMapper.selectById(senderId);
        String preview = content.length() > 50 ? content.substring(0, 50) + "..." : content;
        n.setContent((u != null ? u.getNickname() : "Someone") + ": " + preview);
        notificationMapper.insert(n);
    }

    @Override
    public List<ChatVO> getChatList(Long userId) {
        List<PrivateMessage> messages = list(new LambdaQueryWrapper<PrivateMessage>()
                .eq(PrivateMessage::getSenderId, userId).or().eq(PrivateMessage::getReceiverId, userId)
                .orderByDesc(PrivateMessage::getCreatedAt));

        Map<Long, ChatVO> chatMap = new LinkedHashMap<>();
        for (PrivateMessage msg : messages) {
            Long friendId = msg.getSenderId().equals(userId) ? msg.getReceiverId() : msg.getSenderId();
            if (chatMap.containsKey(friendId)) continue;

            ChatVO vo = new ChatVO();
            vo.setFriendId(friendId);
            User friend = userMapper.selectById(friendId);
            if (friend != null) {
                vo.setFriendName(friend.getNickname());
                vo.setFriendAvatar(friend.getAvatar());
            }
            vo.setLastMessage(msg.getContent());
            vo.setLastTime(msg.getCreatedAt() != null ? msg.getCreatedAt().toString() : "");

            long unread = count(new LambdaQueryWrapper<PrivateMessage>()
                    .eq(PrivateMessage::getReceiverId, userId)
                    .eq(PrivateMessage::getSenderId, friendId)
                    .eq(PrivateMessage::getIsRead, 0));
            vo.setUnreadCount((int) unread);
            chatMap.put(friendId, vo);
        }
        return new ArrayList<>(chatMap.values());
    }

    @Override
    public List<PrivateMessage> getChatMessages(Long userId, Long friendId, int pageNum, int pageSize) {
        LambdaQueryWrapper<PrivateMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(PrivateMessage::getSenderId, userId).eq(PrivateMessage::getReceiverId, friendId))
               .or(w -> w.eq(PrivateMessage::getSenderId, friendId).eq(PrivateMessage::getReceiverId, userId))
               .orderByDesc(PrivateMessage::getCreatedAt);

        var page = page(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize), wrapper);
        page.getRecords().forEach(msg -> {
            User sender = userMapper.selectById(msg.getSenderId());
            if (sender != null) {
                msg.setSenderName(sender.getNickname());
                msg.setSenderAvatar(sender.getAvatar());
            }
            User receiver = userMapper.selectById(msg.getReceiverId());
            if (receiver != null) {
                msg.setReceiverName(receiver.getNickname());
                msg.setReceiverAvatar(receiver.getAvatar());
            }
        });
        return page.getRecords();
    }

    @Override
    public int getUnreadCount(Long userId) {
        return (int) count(new LambdaQueryWrapper<PrivateMessage>()
                .eq(PrivateMessage::getReceiverId, userId).eq(PrivateMessage::getIsRead, 0));
    }

    @Override
    @Transactional
    public void markAsRead(Long userId, Long friendId) {
        List<PrivateMessage> unread = list(new LambdaQueryWrapper<PrivateMessage>()
                .eq(PrivateMessage::getReceiverId, userId)
                .eq(PrivateMessage::getSenderId, friendId)
                .eq(PrivateMessage::getIsRead, 0));
        for (PrivateMessage msg : unread) {
            msg.setIsRead(1);
            updateById(msg);
        }
    }
}
