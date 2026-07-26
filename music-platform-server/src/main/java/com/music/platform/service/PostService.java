package com.music.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.platform.common.result.PageResult;
import com.music.platform.dto.PostDTO;
import com.music.platform.dto.PostCommentDTO;
import com.music.platform.entity.Post;
import com.music.platform.entity.PostComment;
import com.music.platform.vo.PostVO;

public interface PostService extends IService<Post> {
    Long createPost(Long userId, PostDTO dto);
    PostVO getPostDetail(Long id, Long currentUserId);
    void deletePost(Long userId, Long postId);
    void likePost(Long userId, Long postId);
    PageResult<PostVO> getPosts(int pageNum, int pageSize, Long currentUserId);
    PageResult<PostVO> getUserPosts(Long userId, int pageNum, int pageSize, Long currentUserId);
    void addPostComment(Long userId, Long postId, PostCommentDTO dto);
    PageResult<PostComment> getPostComments(Long postId, int pageNum, int pageSize);
}
