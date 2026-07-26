package com.music.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.platform.common.result.PageResult;
import com.music.platform.dto.CommentDTO;
import com.music.platform.entity.Comment;

public interface CommentService extends IService<Comment> {
    void addComment(Long userId, CommentDTO dto);
    void deleteComment(Long userId, Long commentId);
    PageResult<Comment> getMusicComments(Long musicId, int pageNum, int pageSize);
    void likeComment(Long userId, Long commentId);
    PageResult<Comment> getUserComments(Long userId, int pageNum, int pageSize);
}
