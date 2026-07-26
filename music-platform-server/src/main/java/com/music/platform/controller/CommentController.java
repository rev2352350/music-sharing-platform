package com.music.platform.controller;

import com.music.platform.common.result.PageResult;
import com.music.platform.common.result.R;
import com.music.platform.common.utils.UserContext;
import com.music.platform.dto.CommentDTO;
import com.music.platform.entity.Comment;
import com.music.platform.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    public R<Void> addComment(@RequestBody CommentDTO dto) {
        commentService.addComment(UserContext.getCurrentUserId(), dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> deleteComment(@PathVariable Long id) {
        commentService.deleteComment(UserContext.getCurrentUserId(), id);
        return R.ok();
    }

    @GetMapping("/music/{musicId}")
    public R<PageResult<Comment>> getMusicComments(
            @PathVariable Long musicId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(commentService.getMusicComments(musicId, pageNum, pageSize));
    }

    @PostMapping("/{id}/like")
    public R<Void> likeComment(@PathVariable Long id) {
        commentService.likeComment(UserContext.getCurrentUserId(), id);
        return R.ok();
    }
}
