package com.music.platform.controller;

import com.music.platform.common.result.PageResult;
import com.music.platform.common.result.R;
import com.music.platform.common.utils.UserContext;
import com.music.platform.dto.UserUpdateDTO;
import com.music.platform.entity.Comment;
import com.music.platform.entity.Rating;
import com.music.platform.service.*;
import com.music.platform.vo.MusicVO;
import com.music.platform.vo.PlaylistVO;
import com.music.platform.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final PlaylistService playlistService;
    private final CollectionService collectionService;
    private final CommentService commentService;
    private final RatingService ratingService;
    private final PostService postService;
    private final MusicService musicService;

    @GetMapping("/{id}")
    public R<UserVO> getUser(@PathVariable Long id) {
        return R.ok(userService.getUserVO(id));
    }

    @PutMapping("/profile")
    public R<UserVO> updateProfile(@RequestBody UserUpdateDTO dto) {
        return R.ok(userService.updateProfile(dto));
    }

    @PostMapping("/avatar")
    public R<String> uploadAvatar(@RequestParam("file") MultipartFile file) throws IOException {
        return R.ok(userService.uploadAvatar(file.getBytes(), file.getOriginalFilename()));
    }

    @GetMapping("/{id}/playlists")
    public R<PageResult<PlaylistVO>> getUserPlaylists(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        Long currentUserId = null;
        try { currentUserId = UserContext.getCurrentUserId(); } catch (Exception ignored) {}
        return R.ok(playlistService.getUserPlaylists(id, currentUserId, pageNum, pageSize));
    }

    @GetMapping("/{id}/collections")
    public R<PageResult<com.music.platform.vo.MusicVO>> getUserCollections(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(collectionService.getUserCollections(id, pageNum, pageSize));
    }

    @GetMapping("/{id}/comments")
    public R<PageResult<Comment>> getUserComments(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(commentService.getUserComments(id, pageNum, pageSize));
    }

    @GetMapping("/{id}/posts")
    public R<PageResult<com.music.platform.vo.PostVO>> getUserPosts(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        Long currentUserId = null;
        try { currentUserId = UserContext.getCurrentUserId(); } catch (Exception ignored) {}
        return R.ok(postService.getUserPosts(id, pageNum, pageSize, currentUserId));
    }

    @GetMapping("/{id}/ratings")
    public R<PageResult<Rating>> getUserRatings(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(ratingService.getUserRatings(id, pageNum, pageSize));
    }

    @GetMapping("/me/downloads")
    public R<PageResult<com.music.platform.vo.MusicVO>> getMyDownloads(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        Long userId = UserContext.getCurrentUserId();
        return R.ok(collectionService.getUserCollections(userId, pageNum, pageSize));
    }

    @GetMapping("/{id}/uploaded")
    public R<PageResult<com.music.platform.vo.MusicVO>> getUserUploadedMusic(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(musicService.getUserUploadedMusic(id, pageNum, pageSize));
    }
}
