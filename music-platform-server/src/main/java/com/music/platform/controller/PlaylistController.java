package com.music.platform.controller;

import com.music.platform.common.result.PageResult;
import com.music.platform.common.result.R;
import com.music.platform.common.utils.UserContext;
import com.music.platform.dto.PlaylistDTO;
import com.music.platform.service.PlaylistService;
import com.music.platform.vo.PlaylistVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/playlists")
@RequiredArgsConstructor
public class PlaylistController {

    private final PlaylistService playlistService;

    @PostMapping
    public R<Long> createPlaylist(@RequestBody PlaylistDTO dto) {
        return R.ok(playlistService.createPlaylist(UserContext.getCurrentUserId(), dto));
    }

    @GetMapping("/{id}")
    public R<PlaylistVO> getPlaylistDetail(@PathVariable Long id) {
        Long currentUserId = null;
        try { currentUserId = UserContext.getCurrentUserId(); } catch (Exception ignored) {}
        return R.ok(playlistService.getPlaylistDetail(id, currentUserId));
    }

    @PutMapping("/{id}")
    public R<Void> updatePlaylist(@PathVariable Long id, @RequestBody PlaylistDTO dto) {
        playlistService.updatePlaylist(id, UserContext.getCurrentUserId(), dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> deletePlaylist(@PathVariable Long id) {
        playlistService.deletePlaylist(id, UserContext.getCurrentUserId());
        return R.ok();
    }

    @PostMapping("/{id}/music")
    public R<Void> addMusicToPlaylist(@PathVariable Long id, @RequestParam Long musicId) {
        playlistService.addMusicToPlaylist(id, UserContext.getCurrentUserId(), musicId);
        return R.ok();
    }

    @DeleteMapping("/{id}/music/{musicId}")
    public R<Void> removeMusicFromPlaylist(@PathVariable Long id, @PathVariable Long musicId) {
        playlistService.removeMusicFromPlaylist(id, UserContext.getCurrentUserId(), musicId);
        return R.ok();
    }
}
