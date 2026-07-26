package com.music.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.platform.common.result.PageResult;
import com.music.platform.entity.Rating;

public interface RatingService extends IService<Rating> {
    void rate(Long userId, Long musicId, Integer score);
    void updateRating(Long userId, Long musicId, Integer score);
    Integer getMyRating(Long userId, Long musicId);
    PageResult<Rating> getUserRatings(Long userId, int pageNum, int pageSize);
}
