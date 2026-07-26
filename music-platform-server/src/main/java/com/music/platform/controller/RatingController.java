package com.music.platform.controller;

import com.music.platform.common.result.R;
import com.music.platform.common.utils.UserContext;
import com.music.platform.dto.RatingDTO;
import com.music.platform.service.RatingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ratings")
@RequiredArgsConstructor
public class RatingController {

    private final RatingService ratingService;

    @PostMapping("/{musicId}")
    public R<Void> rateMusic(@PathVariable Long musicId, @RequestBody RatingDTO dto) {
        ratingService.rate(UserContext.getCurrentUserId(), musicId, dto.getScore());
        return R.ok();
    }

    @PutMapping("/{musicId}")
    public R<Void> updateRating(@PathVariable Long musicId, @RequestBody RatingDTO dto) {
        ratingService.updateRating(UserContext.getCurrentUserId(), musicId, dto.getScore());
        return R.ok();
    }

    @GetMapping("/{musicId}")
    public R<Integer> getMyRating(@PathVariable Long musicId) {
        try {
            Long userId = UserContext.getCurrentUserId();
            return R.ok(ratingService.getMyRating(userId, musicId));
        } catch (Exception e) {
            return R.ok(null);
        }
    }
}
