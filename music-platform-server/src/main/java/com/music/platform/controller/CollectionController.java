package com.music.platform.controller;

import com.music.platform.common.result.R;
import com.music.platform.common.utils.UserContext;
import com.music.platform.service.CollectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/collections")
@RequiredArgsConstructor
public class CollectionController {

    private final CollectionService collectionService;

    @PostMapping
    public R<Boolean> collect(@RequestParam Long musicId) {
        Long userId = UserContext.getCurrentUserId();
        if (collectionService.isCollected(userId, musicId)) {
            collectionService.uncollect(userId, musicId);
            return R.ok(false);
        } else {
            collectionService.collect(userId, musicId);
            return R.ok(true);
        }
    }

    @DeleteMapping("/{musicId}")
    public R<Void> uncollect(@PathVariable Long musicId) {
        collectionService.uncollect(UserContext.getCurrentUserId(), musicId);
        return R.ok();
    }

    @GetMapping("/check/{musicId}")
    public R<Boolean> checkCollected(@PathVariable Long musicId) {
        try {
            Long userId = UserContext.getCurrentUserId();
            return R.ok(collectionService.isCollected(userId, musicId));
        } catch (Exception e) {
            return R.ok(false);
        }
    }
}
