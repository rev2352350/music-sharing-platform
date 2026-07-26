package com.music.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.platform.common.result.PageResult;
import com.music.platform.dto.PlaylistDTO;
import com.music.platform.entity.Playlist;
import com.music.platform.vo.PlaylistVO;

public interface PlaylistService extends IService<Playlist> {
    Long createPlaylist(Long userId, PlaylistDTO dto);
    PlaylistVO getPlaylistDetail(Long id, Long currentUserId);
    void updatePlaylist(Long id, Long userId, PlaylistDTO dto);
    void deletePlaylist(Long id, Long userId);
    void addMusicToPlaylist(Long playlistId, Long userId, Long musicId);
    void removeMusicFromPlaylist(Long playlistId, Long userId, Long musicId);
    PageResult<PlaylistVO> getUserPlaylists(Long userId, Long currentUserId, int pageNum, int pageSize);
}
