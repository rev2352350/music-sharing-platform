package com.music.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.platform.common.exception.BusinessException;
import com.music.platform.common.result.PageResult;
import com.music.platform.common.utils.UserContext;
import com.music.platform.dto.MusicUploadDTO;
import com.music.platform.entity.*;
import com.music.platform.mapper.*;
import com.music.platform.service.MusicService;
import com.music.platform.service.CollectionService;
import com.music.platform.service.RatingService;
import com.music.platform.service.PostService;
import com.music.platform.dto.PostDTO;
import com.music.platform.vo.MusicVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MusicServiceImpl extends ServiceImpl<MusicMapper, Music> implements MusicService {

    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;
    private final MusicTagMapper musicTagMapper;
    private final UserMapper userMapper;
    private final CollectionService collectionService;
    private final RatingService ratingService;
    private final PostService postService;

    @Override
    public Long uploadMusic(MusicUploadDTO dto, String fileUrl, String coverUrl) {
        Long userId = UserContext.getCurrentUserId();
        Music music = new Music();
        music.setTitle(dto.getTitle());
        music.setArtist(dto.getArtist());
        music.setAlbum(dto.getAlbum());
        music.setCategoryId(dto.getCategoryId());
        music.setLanguage(dto.getLanguage());
        music.setReleaseDate(dto.getReleaseDate() != null ? LocalDate.parse(dto.getReleaseDate()) : null);
        music.setDuration(dto.getDuration());
        music.setCoverUrl(coverUrl);
        music.setFileUrl(fileUrl);
        music.setDescription(dto.getDescription());
        music.setLyrics(dto.getLyrics());
        music.setUploaderId(userId);
        music.setRecommender(dto.getRecommender());
        music.setPlayCount(0);
        music.setCollectCount(0);
        music.setAvgScore(BigDecimal.ZERO);
        music.setScoreCount(0);
        music.setStatus(1);
        save(music);

        if (StringUtils.hasText(dto.getTagIds())) {
            String[] tagIdArr = dto.getTagIds().split(",");
            for (String tagId : tagIdArr) {
                MusicTag mt = new MusicTag();
                mt.setMusicId(music.getId());
                mt.setTagId(Long.parseLong(tagId.trim()));
                musicTagMapper.insert(mt);
            }
        }

        if (dto.getShareToPost() == null || dto.getShareToPost()) {
            User uploader = userMapper.selectById(userId);
            String uploaderName = uploader != null ? uploader.getNickname() : "Unknown";
            PostDTO postDTO = new PostDTO();
            postDTO.setMusicId(music.getId());
            if (StringUtils.hasText(dto.getDescription())) {
                postDTO.setContent(uploaderName + " uploaded " + dto.getTitle() + "\n" + dto.getDescription());
            } else {
                postDTO.setContent(uploaderName + " uploaded " + dto.getTitle());
            }
            postService.createPost(userId, postDTO);
        }

        return music.getId();
    }

    @Override
    public MusicVO getMusicDetail(Long id) {
        Music music = getById(id);
        if (music == null) throw new BusinessException("Music not found");
        if (music.getStatus() != 1) throw new BusinessException("Music not approved");
        return toMusicVO(music);
    }

    @Override
    public PageResult<MusicVO> searchMusic(String keyword, Long categoryId, String tag, String recommender, String sort, int pageNum, int pageSize) {
        LambdaQueryWrapper<Music> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Music::getStatus, 1);

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Music::getTitle, keyword)
                    .or().like(Music::getArtist, keyword)
                    .or().like(Music::getRecommender, keyword));
        }
        if (categoryId != null) {
            wrapper.eq(Music::getCategoryId, categoryId);
        }
        if (StringUtils.hasText(recommender)) {
            wrapper.like(Music::getRecommender, recommender);
        }

        if ("hot".equals(sort)) {
            wrapper.orderByDesc(Music::getPlayCount);
        } else if ("score".equals(sort)) {
            wrapper.orderByDesc(Music::getAvgScore);
        } else if ("collect".equals(sort)) {
            wrapper.orderByDesc(Music::getCollectCount);
        } else {
            wrapper.orderByDesc(Music::getCreatedAt);
        }

        Page<Music> page = page(new Page<>(pageNum, pageSize), wrapper);
        List<MusicVO> list = page.getRecords().stream().map(this::toMusicVO).collect(Collectors.toList());
        return new PageResult<>(page.getTotal(), pageNum, pageSize, list);
    }

    @Override
    public void updateMusic(Long id, MusicUploadDTO dto) {
        Music music = getById(id);
        if (music == null) throw new BusinessException("Music not found");
        Long userId = UserContext.getCurrentUserId();
        if (!music.getUploaderId().equals(userId) && !UserContext.isAdmin()) {
            throw new BusinessException("No permission to modify");
        }
        if (dto.getTitle() != null) music.setTitle(dto.getTitle());
        if (dto.getArtist() != null) music.setArtist(dto.getArtist());
        if (dto.getAlbum() != null) music.setAlbum(dto.getAlbum());
        if (dto.getCategoryId() != null) music.setCategoryId(dto.getCategoryId());
        if (dto.getLanguage() != null) music.setLanguage(dto.getLanguage());
        if (dto.getDescription() != null) music.setDescription(dto.getDescription());
        if (dto.getLyrics() != null) music.setLyrics(dto.getLyrics());
        if (dto.getRecommender() != null) music.setRecommender(dto.getRecommender());
        updateById(music);
    }

    @Override
    public void deleteMusic(Long id) {
        Music music = getById(id);
        if (music == null) throw new BusinessException("Music not found");
        Long userId = UserContext.getCurrentUserId();
        if (!music.getUploaderId().equals(userId) && !UserContext.isAdmin()) {
            throw new BusinessException("No permission to delete");
        }
        removeById(id);
    }

    @Override
    public void incrementPlayCount(Long id) {
        baseMapper.incrementPlayCount(id);
    }

    @Override
    public List<MusicVO> getHotMusic(int limit) {
        LambdaQueryWrapper<Music> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Music::getStatus, 1).orderByDesc(Music::getPlayCount).last("LIMIT " + limit);
        return list(wrapper).stream().map(this::toMusicVO).collect(Collectors.toList());
    }

    @Override
    public List<MusicVO> getNewMusic(int limit) {
        LambdaQueryWrapper<Music> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Music::getStatus, 1).orderByDesc(Music::getCreatedAt).last("LIMIT " + limit);
        return list(wrapper).stream().map(this::toMusicVO).collect(Collectors.toList());
    }

    @Override
    public List<MusicVO> getByCategory(Long categoryId, int limit) {
        LambdaQueryWrapper<Music> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Music::getStatus, 1).eq(Music::getCategoryId, categoryId).orderByDesc(Music::getPlayCount).last("LIMIT " + limit);
        return list(wrapper).stream().map(this::toMusicVO).collect(Collectors.toList());
    }

    @Override
    public List<MusicVO> getPersonalRecommend(Long userId, int limit) {
        List<Long> collectedMusicIds = collectionService.lambdaQuery()
                .eq(com.music.platform.entity.UserCollection::getUserId, userId).list()
                .stream().map(com.music.platform.entity.UserCollection::getMusicId).collect(Collectors.toList());

        if (collectedMusicIds.isEmpty()) {
            return getHotMusic(limit);
        }

        List<Long> userTagIds = musicTagMapper.selectList(
                new LambdaQueryWrapper<MusicTag>().in(MusicTag::getMusicId, collectedMusicIds)
        ).stream().map(MusicTag::getTagId).collect(Collectors.toList());

        if (userTagIds.isEmpty()) {
            return getHotMusic(limit);
        }

        List<Long> candidateMusicIds = musicTagMapper.selectList(
                new LambdaQueryWrapper<MusicTag>().in(MusicTag::getTagId, userTagIds)
                        .notIn(MusicTag::getMusicId, collectedMusicIds)
        ).stream().map(MusicTag::getMusicId).distinct().limit(limit).collect(Collectors.toList());

        if (candidateMusicIds.isEmpty()) {
            return getHotMusic(limit);
        }

        LambdaQueryWrapper<Music> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Music::getStatus, 1).in(Music::getId, candidateMusicIds).orderByDesc(Music::getPlayCount).last("LIMIT " + limit);
        return list(wrapper).stream().map(this::toMusicVO).collect(Collectors.toList());
    }

    @Override
    public List<MusicVO> getRelatedMusic(Long musicId, int limit) {
        List<Long> tagIds = musicTagMapper.selectTagIdsByMusicId(musicId);
        if (tagIds.isEmpty()) {
            return getHotMusic(limit);
        }
        List<Long> relatedIds = musicTagMapper.selectList(
                new LambdaQueryWrapper<MusicTag>().in(MusicTag::getTagId, tagIds).ne(MusicTag::getMusicId, musicId)
        ).stream().map(MusicTag::getMusicId).distinct().limit(limit).collect(Collectors.toList());

        if (relatedIds.isEmpty()) return getHotMusic(limit);

        LambdaQueryWrapper<Music> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Music::getStatus, 1).in(Music::getId, relatedIds).orderByDesc(Music::getPlayCount).last("LIMIT " + limit);
        return list(wrapper).stream().map(this::toMusicVO).collect(Collectors.toList());
    }

    @Override
    public PageResult<MusicVO> getPendingMusic(int pageNum, int pageSize) {
        LambdaQueryWrapper<Music> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Music::getStatus, 0).orderByDesc(Music::getCreatedAt);
        Page<Music> page = page(new Page<>(pageNum, pageSize), wrapper);
        List<MusicVO> list = page.getRecords().stream().map(this::toMusicVO).collect(Collectors.toList());
        return new PageResult<>(page.getTotal(), pageNum, pageSize, list);
    }

    @Override
    public void auditMusic(Long id, Integer status) {
        Music music = getById(id);
        if (music == null) throw new BusinessException("Music not found");
        music.setStatus(status);
        updateById(music);
    }

    @Override
    public PageResult<MusicVO> getUserUploadedMusic(Long userId, int pageNum, int pageSize) {
        LambdaQueryWrapper<Music> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Music::getUploaderId, userId).eq(Music::getStatus, 1).orderByDesc(Music::getCreatedAt);
        Page<Music> page = page(new Page<>(pageNum, pageSize), wrapper);
        List<MusicVO> list = page.getRecords().stream().map(this::toMusicVO).collect(Collectors.toList());
        return new PageResult<>(page.getTotal(), pageNum, pageSize, list);
    }

    private MusicVO toMusicVO(Music music) {
        MusicVO vo = new MusicVO();
        vo.setId(music.getId());
        vo.setTitle(music.getTitle());
        vo.setArtist(music.getArtist());
        vo.setAlbum(music.getAlbum());
        vo.setCategoryId(music.getCategoryId());
        vo.setLanguage(music.getLanguage());
        vo.setReleaseDate(music.getReleaseDate());
        vo.setDuration(music.getDuration());
        vo.setCoverUrl(music.getCoverUrl());
        vo.setFileUrl(music.getFileUrl());
        vo.setDescription(music.getDescription());
        vo.setLyrics(music.getLyrics());
        vo.setUploaderId(music.getUploaderId());
        vo.setRecommender(music.getRecommender());
        vo.setPlayCount(music.getPlayCount());
        vo.setCollectCount(music.getCollectCount());
        vo.setAvgScore(music.getAvgScore());
        vo.setScoreCount(music.getScoreCount());
        vo.setCreatedAt(music.getCreatedAt());

        if (music.getCategoryId() != null) {
            Category cat = categoryMapper.selectById(music.getCategoryId());
            if (cat != null) vo.setCategoryName(cat.getName());
        }
        if (music.getUploaderId() != null) {
            User uploader = userMapper.selectById(music.getUploaderId());
            if (uploader != null) vo.setUploaderName(uploader.getNickname());
        }

        List<Long> tagIds = musicTagMapper.selectTagIdsByMusicId(music.getId());
        if (!tagIds.isEmpty()) {
            List<String> tagNames = tagMapper.selectBatchIds(tagIds).stream().map(Tag::getName).collect(Collectors.toList());
            vo.setTags(tagNames);
        } else {
            vo.setTags(Collections.emptyList());
        }

        try {
            Long currentUserId = UserContext.getCurrentUserId();
            vo.setCollected(collectionService.isCollected(currentUserId, music.getId()));
            vo.setMyScore(ratingService.getMyRating(currentUserId, music.getId()));
        } catch (Exception e) {
            vo.setCollected(false);
            vo.setMyScore(null);
        }
        return vo;
    }
}
