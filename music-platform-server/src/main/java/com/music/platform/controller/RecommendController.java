package com.music.platform.controller;

import com.music.platform.common.result.R;
import com.music.platform.common.utils.UserContext;
import com.music.platform.service.MusicService;
import com.music.platform.vo.MusicVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/recommend")
@RequiredArgsConstructor
public class RecommendController {

    private final MusicService musicService;

    @GetMapping("/hot")
    public R<List<MusicVO>> hotRecommend(@RequestParam(defaultValue = "10") int limit) {
        return R.ok(musicService.getHotMusic(limit));
    }

    @GetMapping("/new")
    public R<List<MusicVO>> newRecommend(@RequestParam(defaultValue = "10") int limit) {
        return R.ok(musicService.getNewMusic(limit));
    }

    @GetMapping("/by-category/{categoryId}")
    public R<List<MusicVO>> categoryRecommend(@PathVariable Long categoryId, @RequestParam(defaultValue = "10") int limit) {
        return R.ok(musicService.getByCategory(categoryId, limit));
    }

    @GetMapping("/personal")
    public R<List<MusicVO>> personalRecommend(@RequestParam(defaultValue = "10") int limit) {
        try {
            Long userId = UserContext.getCurrentUserId();
            return R.ok(musicService.getPersonalRecommend(userId, limit));
        } catch (Exception e) {
            return R.ok(musicService.getHotMusic(limit));
        }
    }
}
