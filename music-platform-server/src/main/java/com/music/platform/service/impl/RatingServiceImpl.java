package com.music.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.platform.common.exception.BusinessException;
import com.music.platform.common.result.PageResult;
import com.music.platform.entity.Music;
import com.music.platform.entity.Rating;
import com.music.platform.mapper.MusicMapper;
import com.music.platform.mapper.RatingMapper;
import com.music.platform.service.RatingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class RatingServiceImpl extends ServiceImpl<RatingMapper, Rating> implements RatingService {

    private final MusicMapper musicMapper;

    @Override
    @Transactional
    public void rate(Long userId, Long musicId, Integer score) {
        Rating existing = getOne(new LambdaQueryWrapper<Rating>()
                .eq(Rating::getUserId, userId).eq(Rating::getMusicId, musicId));
        if (existing != null) {
            existing.setScore(score);
            updateById(existing);
        } else {
            Rating r = new Rating();
            r.setUserId(userId);
            r.setMusicId(musicId);
            r.setScore(score);
            save(r);
        }
        recalculateAvgScore(musicId);
    }

    @Override
    @Transactional
    public void updateRating(Long userId, Long musicId, Integer score) {
        Rating r = getOne(new LambdaQueryWrapper<Rating>()
                .eq(Rating::getUserId, userId).eq(Rating::getMusicId, musicId));
        if (r == null) throw new BusinessException("Not yet rated");
        r.setScore(score);
        updateById(r);
        recalculateAvgScore(musicId);
    }

    @Override
    public Integer getMyRating(Long userId, Long musicId) {
        Rating r = getOne(new LambdaQueryWrapper<Rating>()
                .eq(Rating::getUserId, userId).eq(Rating::getMusicId, musicId));
        return r != null ? r.getScore() : null;
    }

    @Override
    public PageResult<Rating> getUserRatings(Long userId, int pageNum, int pageSize) {
        LambdaQueryWrapper<Rating> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Rating::getUserId, userId).orderByDesc(Rating::getCreatedAt);
        Page<Rating> page = page(new Page<>(pageNum, pageSize), wrapper);
        return new PageResult<>(page.getTotal(), pageNum, pageSize, page.getRecords());
    }

    private void recalculateAvgScore(Long musicId) {
        var ratings = list(new LambdaQueryWrapper<Rating>().eq(Rating::getMusicId, musicId));
        if (ratings.isEmpty()) return;
        double avg = ratings.stream().mapToInt(Rating::getScore).average().orElse(0);
        Music music = musicMapper.selectById(musicId);
        if (music != null) {
            music.setAvgScore(BigDecimal.valueOf(avg).setScale(1, RoundingMode.HALF_UP));
            music.setScoreCount(ratings.size());
            musicMapper.updateById(music);
        }
    }
}
