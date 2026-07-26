package com.music.platform.controller;

import com.music.platform.common.result.PageResult;
import com.music.platform.common.result.R;
import com.music.platform.common.utils.UserContext;
import com.music.platform.dto.PostCommentDTO;
import com.music.platform.dto.PostDTO;
import com.music.platform.entity.PostComment;
import com.music.platform.service.PostService;
import com.music.platform.vo.PostVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @PostMapping
    public R<Long> createPost(@RequestBody PostDTO dto) {
        return R.ok(postService.createPost(UserContext.getCurrentUserId(), dto));
    }

    @GetMapping
    public R<PageResult<PostVO>> getPosts(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        Long currentUserId = null;
        try { currentUserId = UserContext.getCurrentUserId(); } catch (Exception ignored) {}
        return R.ok(postService.getPosts(pageNum, pageSize, currentUserId));
    }

    @GetMapping("/{id}")
    public R<PostVO> getPostDetail(@PathVariable Long id) {
        Long currentUserId = null;
        try { currentUserId = UserContext.getCurrentUserId(); } catch (Exception ignored) {}
        return R.ok(postService.getPostDetail(id, currentUserId));
    }

    @DeleteMapping("/{id}")
    public R<Void> deletePost(@PathVariable Long id) {
        postService.deletePost(UserContext.getCurrentUserId(), id);
        return R.ok();
    }

    @PostMapping("/{id}/like")
    public R<Void> likePost(@PathVariable Long id) {
        postService.likePost(UserContext.getCurrentUserId(), id);
        return R.ok();
    }

    @GetMapping("/{id}/comments")
    public R<PageResult<PostComment>> getPostComments(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(postService.getPostComments(id, pageNum, pageSize));
    }

    @PostMapping("/{id}/comments")
    public R<Void> addPostComment(@PathVariable Long id, @RequestBody PostCommentDTO dto) {
        postService.addPostComment(UserContext.getCurrentUserId(), id, dto);
        return R.ok();
    }
}
