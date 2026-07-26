package com.music.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.platform.entity.Friendship;
import com.music.platform.entity.User;
import java.util.List;

public interface FriendshipService extends IService<Friendship> {
    void sendRequest(Long userId, Long friendId);
    void acceptRequest(Long userId, Long requestId);
    void rejectRequest(Long userId, Long requestId);
    List<User> getFriendList(Long userId);
    List<Friendship> getPendingRequests(Long userId);
    int getFriendStatus(Long userId, Long targetId);
}
