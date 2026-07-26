package com.music.platform.controller;

import com.music.platform.common.result.R;
import com.music.platform.common.utils.UserContext;
import com.music.platform.entity.Friendship;
import com.music.platform.entity.User;
import com.music.platform.service.FriendshipService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/friends")
@RequiredArgsConstructor
public class FriendshipController {

    private final FriendshipService friendshipService;

    @PostMapping("/request")
    public R<Void> sendRequest(@RequestParam Long friendId) {
        friendshipService.sendRequest(UserContext.getCurrentUserId(), friendId);
        return R.ok();
    }

    @PostMapping("/accept/{requestId}")
    public R<Void> acceptRequest(@PathVariable Long requestId) {
        friendshipService.acceptRequest(UserContext.getCurrentUserId(), requestId);
        return R.ok();
    }

    @PostMapping("/reject/{requestId}")
    public R<Void> rejectRequest(@PathVariable Long requestId) {
        friendshipService.rejectRequest(UserContext.getCurrentUserId(), requestId);
        return R.ok();
    }

    @GetMapping("/list")
    public R<List<User>> getFriendList() {
        return R.ok(friendshipService.getFriendList(UserContext.getCurrentUserId()));
    }

    @GetMapping("/pending")
    public R<List<Friendship>> getPendingRequests() {
        List<Friendship> list = friendshipService.getPendingRequests(UserContext.getCurrentUserId());
        return R.ok(list);
    }

    @GetMapping("/status")
    public R<Integer> getFriendStatus(@RequestParam Long targetId) {
        return R.ok(friendshipService.getFriendStatus(UserContext.getCurrentUserId(), targetId));
    }
}
