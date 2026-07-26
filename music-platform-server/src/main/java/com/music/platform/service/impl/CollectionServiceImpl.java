package com.music.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.platform.common.exception.BusinessException;
import com.music.platform.common.result.PageResult;
import com.music.platform.entity.UserCollection;
import com.music.platform.entity.Music;
import com.music.platform.mapper.CollectionMapper;
import com.music.platform.mapper.MusicMapper;
import com.music.platform.service.CollectionService;
import com.music.platform.vo.MusicVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CollectionServiceImpl extends ServiceImpl<CollectionMapper, UserCollection> implements CollectionService {

    private final MusicMapper musicMapper;

    @Override
    @Transactional
    public void collect(Long userId, Long musicId) {
        long count = count(new LambdaQueryWrapper<UserCollection>()
                .eq(UserCollection::getUserId, userId).eq(UserCollection::getMusicId, musicId));
        if (count > 0) throw new BusinessException("Already collected");
        UserCollection c = new UserCollection();
        c.setUserId(userId);
        c.setMusicId(musicId);
        save(c);
        musicMapper.updateCollectCount(musicId, 1);
    }

    @Override
    @Transactional
    public void uncollect(Long userId, Long musicId) {
        boolean removed = remove(new LambdaQueryWrapper<UserCollection>()
                .eq(UserCollection::getUserId, userId).eq(UserCollection::getMusicId, musicId));
        if (removed) {
            musicMapper.updateCollectCount(musicId, -1);
        }
    }

    @Override
    public boolean isCollected(Long userId, Long musicId) {
        return count(new LambdaQueryWrapper<UserCollection>()
                .eq(UserCollection::getUserId, userId).eq(UserCollection::getMusicId, musicId)) > 0;
    }

    @Override
    public PageResult<MusicVO> getUserCollections(Long userId, int pageNum, int pageSize) {
        Page<UserCollection> colPage = page(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<UserCollection>().eq(UserCollection::getUserId, userId).orderByDesc(UserCollection::getCreatedAt));
        List<MusicVO> list = colPage.getRecords().stream().map(c -> {
            Music m = musicMapper.selectById(c.getMusicId());
            if (m == null) return null;
            MusicVO vo = new MusicVO();
            vo.setId(m.getId());
            vo.setTitle(m.getTitle());
            vo.setArtist(m.getArtist());
            vo.setAlbum(m.getAlbum());
            vo.setDuration(m.getDuration());
            vo.setCoverUrl(m.getCoverUrl());
            vo.setPlayCount(m.getPlayCount());
            vo.setAvgScore(m.getAvgScore());
            vo.setCollectCount(m.getCollectCount());
            return vo;
        }).filter(vo -> vo != null).collect(Collectors.toList());
        return new PageResult<>(colPage.getTotal(), pageNum, pageSize, list);
    }
}
