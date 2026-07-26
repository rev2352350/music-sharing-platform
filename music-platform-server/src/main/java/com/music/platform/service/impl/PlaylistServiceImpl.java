package com.music.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.platform.common.exception.BusinessException;
import com.music.platform.common.result.PageResult;
import com.music.platform.dto.PlaylistDTO;
import com.music.platform.entity.*;
import com.music.platform.mapper.*;
import com.music.platform.service.PlaylistService;
import com.music.platform.vo.MusicVO;
import com.music.platform.vo.PlaylistVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PlaylistServiceImpl extends ServiceImpl<PlaylistMapper, Playlist> implements PlaylistService {

    private final PlaylistMusicMapper playlistMusicMapper;
    private final MusicMapper musicMapper;
    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;
    private final MusicTagMapper musicTagMapper;

    @Override
    public Long createPlaylist(Long userId, PlaylistDTO dto) {
        Playlist p = new Playlist();
        p.setUserId(userId);
        p.setName(dto.getName());
        p.setDescription(dto.getDescription());
        p.setIsPublic(dto.getIsPublic() != null ? dto.getIsPublic() : 1);
        save(p);
        return p.getId();
    }

    @Override
    public PlaylistVO getPlaylistDetail(Long id, Long currentUserId) {
        Playlist p = getById(id);
        if (p == null) throw new BusinessException("Playlist not found");
        if (p.getIsPublic() == 0 && !p.getUserId().equals(currentUserId)) {
            throw new BusinessException("Private playlist cannot be viewed");
        }
        return toPlaylistVO(p, currentUserId);
    }

    @Override
    public void updatePlaylist(Long id, Long userId, PlaylistDTO dto) {
        Playlist p = getById(id);
        if (p == null) throw new BusinessException("Playlist not found");
        if (!p.getUserId().equals(userId)) throw new BusinessException("No permission to modify");
        if (dto.getName() != null) p.setName(dto.getName());
        if (dto.getDescription() != null) p.setDescription(dto.getDescription());
        if (dto.getIsPublic() != null) p.setIsPublic(dto.getIsPublic());
        updateById(p);
    }

    @Override
    public void deletePlaylist(Long id, Long userId) {
        Playlist p = getById(id);
        if (p == null) throw new BusinessException("Playlist not found");
        if (!p.getUserId().equals(userId)) throw new BusinessException("No permission to delete");
        removeById(id);
        playlistMusicMapper.delete(new LambdaQueryWrapper<PlaylistMusic>().eq(PlaylistMusic::getPlaylistId, id));
    }

    @Override
    @Transactional
    public void addMusicToPlaylist(Long playlistId, Long userId, Long musicId) {
        Playlist p = getById(playlistId);
        if (p == null || !p.getUserId().equals(userId)) throw new BusinessException("No permission to operate");
        long count = playlistMusicMapper.selectCount(new LambdaQueryWrapper<PlaylistMusic>()
                .eq(PlaylistMusic::getPlaylistId, playlistId).eq(PlaylistMusic::getMusicId, musicId));
        if (count > 0) throw new BusinessException("Song already in playlist");
        PlaylistMusic pm = new PlaylistMusic();
        pm.setPlaylistId(playlistId);
        pm.setMusicId(musicId);
        pm.setSortOrder(Math.toIntExact(playlistMusicMapper.selectCount(
                new LambdaQueryWrapper<PlaylistMusic>().eq(PlaylistMusic::getPlaylistId, playlistId))));
        playlistMusicMapper.insert(pm);
    }

    @Override
    @Transactional
    public void removeMusicFromPlaylist(Long playlistId, Long userId, Long musicId) {
        Playlist p = getById(playlistId);
        if (p == null || !p.getUserId().equals(userId)) throw new BusinessException("No permission to operate");
        playlistMusicMapper.delete(new LambdaQueryWrapper<PlaylistMusic>()
                .eq(PlaylistMusic::getPlaylistId, playlistId).eq(PlaylistMusic::getMusicId, musicId));
    }

    @Override
    public PageResult<PlaylistVO> getUserPlaylists(Long userId, Long currentUserId, int pageNum, int pageSize) {
        LambdaQueryWrapper<Playlist> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Playlist::getUserId, userId);
        if (!userId.equals(currentUserId)) {
            wrapper.eq(Playlist::getIsPublic, 1);
        }
        wrapper.orderByDesc(Playlist::getCreatedAt);
        Page<Playlist> page = page(new Page<>(pageNum, pageSize), wrapper);
        List<PlaylistVO> list = page.getRecords().stream()
                .map(p -> toPlaylistVO(p, currentUserId)).collect(Collectors.toList());
        return new PageResult<>(page.getTotal(), pageNum, pageSize, list);
    }

    private PlaylistVO toPlaylistVO(Playlist p, Long currentUserId) {
        PlaylistVO vo = new PlaylistVO();
        vo.setId(p.getId());
        vo.setUserId(p.getUserId());
        vo.setName(p.getName());
        vo.setDescription(p.getDescription());
        vo.setCoverUrl(p.getCoverUrl());
        vo.setIsPublic(p.getIsPublic());
        vo.setCreatedAt(p.getCreatedAt());
        vo.setUpdatedAt(p.getUpdatedAt());

        User u = userMapper.selectById(p.getUserId());
        if (u != null) vo.setUsername(u.getNickname());

        long musicCount = playlistMusicMapper.selectCount(
                new LambdaQueryWrapper<PlaylistMusic>().eq(PlaylistMusic::getPlaylistId, p.getId()));
        vo.setMusicCount((int) musicCount);

        List<PlaylistMusic> pmList = playlistMusicMapper.selectList(
                new LambdaQueryWrapper<PlaylistMusic>().eq(PlaylistMusic::getPlaylistId, p.getId())
                        .orderByAsc(PlaylistMusic::getSortOrder));
        if (!pmList.isEmpty()) {
            List<Long> musicIds = pmList.stream().map(PlaylistMusic::getMusicId).collect(Collectors.toList());
            List<Music> musics = musicMapper.selectBatchIds(musicIds);
            vo.setMusics(musics.stream().map(m -> {
                MusicVO mv = new MusicVO();
                mv.setId(m.getId());
                mv.setTitle(m.getTitle());
                mv.setArtist(m.getArtist());
                mv.setAlbum(m.getAlbum());
                mv.setDuration(m.getDuration());
                mv.setCoverUrl(m.getCoverUrl());
                mv.setPlayCount(m.getPlayCount());
                mv.setAvgScore(m.getAvgScore());
                return mv;
            }).collect(Collectors.toList()));
        } else {
            vo.setMusics(Collections.emptyList());
        }
        return vo;
    }
}
