package com.music.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.platform.common.exception.BusinessException;
import com.music.platform.entity.Friendship;
import com.music.platform.entity.Notification;
import com.music.platform.entity.User;
import com.music.platform.mapper.FriendshipMapper;
import com.music.platform.mapper.NotificationMapper;
import com.music.platform.mapper.UserMapper;
import com.music.platform.service.FriendshipService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FriendshipServiceImpl extends ServiceImpl<FriendshipMapper, Friendship> implements FriendshipService {

    private final UserMapper userMapper;
    private final NotificationMapper notificationMapper;

    @Override
    @Transactional
    public void sendRequest(Long userId, Long friendId) {
        if (userId.equals(friendId)) throw new BusinessException("Cannot add yourself");
        Friendship existing = getOne(new LambdaQueryWrapper<Friendship>()
                .eq(Friendship::getUserId, userId).eq(Friendship::getFriendId, friendId));
        if (existing != null) {
            if (existing.getStatus() == 0) throw new BusinessException("Request already sent");
            if (existing.getStatus() == 1) throw new BusinessException("Already friends");
        }
        Friendship reverse = getOne(new LambdaQueryWrapper<Friendship>()
                .eq(Friendship::getUserId, friendId).eq(Friendship::getFriendId, userId));
        if (reverse != null && reverse.getStatus() == 1) throw new BusinessException("Already friends");

        Friendship f = new Friendship();
        f.setUserId(userId);
        f.setFriendId(friendId);
        f.setStatus(0);
        save(f);

        Notification n = new Notification();
        n.setUserId(friendId);
        n.setType(2);
        n.setFromUserId(userId);
        n.setTargetId(f.getId());
        User u = userMapper.selectById(userId);
        n.setContent(u != null ? u.getNickname() + " requested to be your friend" : "Friend request");
        notificationMapper.insert(n);
    }

    @Override
    @Transactional
    public void acceptRequest(Long userId, Long requestId) {
        Friendship f = getById(requestId);
        if (f == null || !f.getFriendId().equals(userId) || f.getStatus() != 0)
            throw new BusinessException("Invalid request");
        f.setStatus(1);
        updateById(f);

        Friendship reverse = new Friendship();
        reverse.setUserId(userId);
        reverse.setFriendId(f.getUserId());
        reverse.setStatus(1);
        save(reverse);

        Notification n = new Notification();
        n.setUserId(f.getUserId());
        n.setType(3);
        n.setFromUserId(userId);
        User u = userMapper.selectById(userId);
        n.setContent(u != null ? u.getNickname() + " accepted your friend request" : "Friend request accepted");
        notificationMapper.insert(n);
    }

    @Override
    @Transactional
    public void rejectRequest(Long userId, Long requestId) {
        Friendship f = getById(requestId);
        if (f == null || !f.getFriendId().equals(userId) || f.getStatus() != 0)
            throw new BusinessException("Invalid request");
        f.setStatus(2);
        updateById(f);
    }

    @Override
    public List<User> getFriendList(Long userId) {
        List<Friendship> list = list(new LambdaQueryWrapper<Friendship>()
                .eq(Friendship::getUserId, userId).eq(Friendship::getStatus, 1));
        List<User> friends = new ArrayList<>();
        for (Friendship f : list) {
            User u = userMapper.selectById(f.getFriendId());
            if (u != null) friends.add(u);
        }
        return friends;
    }

    @Override
    public List<Friendship> getPendingRequests(Long userId) {
        return list(new LambdaQueryWrapper<Friendship>()
                .eq(Friendship::getFriendId, userId).eq(Friendship::getStatus, 0)
                .orderByDesc(Friendship::getCreatedAt));
    }

    @Override
    public int getFriendStatus(Long userId, Long targetId) {
        Friendship f = getOne(new LambdaQueryWrapper<Friendship>()
                .eq(Friendship::getUserId, userId).eq(Friendship::getFriendId, targetId));
        if (f == null) {
            Friendship r = getOne(new LambdaQueryWrapper<Friendship>()
                    .eq(Friendship::getUserId, targetId).eq(Friendship::getFriendId, userId));
            if (r != null && r.getStatus() == 0) return 3;
            return 0;
        }
        return f.getStatus() == 0 ? 2 : 1;
    }
}
