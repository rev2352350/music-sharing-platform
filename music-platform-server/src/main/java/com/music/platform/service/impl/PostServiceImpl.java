package com.music.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.platform.common.exception.BusinessException;
import com.music.platform.common.result.PageResult;
import com.music.platform.dto.PostCommentDTO;
import com.music.platform.dto.PostDTO;
import com.music.platform.entity.*;
import com.music.platform.mapper.*;
import com.music.platform.service.PostService;
import com.music.platform.vo.PostVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements PostService {

    private final PostCommentMapper postCommentMapper;
    private final LikeRecordMapper likeRecordMapper;
    private final UserMapper userMapper;
    private final MusicMapper musicMapper;
    private final PlaylistMapper playlistMapper;

    @Override
    public Long createPost(Long userId, PostDTO dto) {
        Post p = new Post();
        p.setUserId(userId);
        p.setContent(dto.getContent());
        p.setMusicId(dto.getMusicId());
        p.setPlaylistId(dto.getPlaylistId());
        p.setLikeCount(0);
        p.setCommentCount(0);
        p.setStatus(1);
        save(p);
        return p.getId();
    }

    @Override
    public PostVO getPostDetail(Long id, Long currentUserId) {
        Post p = getById(id);
        if (p == null) throw new BusinessException("Post not found");
        return toPostVO(p, currentUserId);
    }

    @Override
    public void deletePost(Long userId, Long postId) {
        Post p = getById(postId);
        if (p == null) throw new BusinessException("Post not found");
        if (!p.getUserId().equals(userId)) throw new BusinessException("No permission to delete");
        removeById(postId);
    }

    @Override
    public void likePost(Long userId, Long postId) {
        LikeRecord existing = likeRecordMapper.selectOne(new LambdaQueryWrapper<LikeRecord>()
                .eq(LikeRecord::getUserId, userId).eq(LikeRecord::getTargetId, postId).eq(LikeRecord::getTargetType, 1));
        Post p = getById(postId);
        if (p == null) throw new BusinessException("Post not found");
        if (existing != null) {
            likeRecordMapper.deleteById(existing.getId());
            p.setLikeCount(Math.max(0, p.getLikeCount() - 1));
        } else {
            LikeRecord lr = new LikeRecord();
            lr.setUserId(userId);
            lr.setTargetId(postId);
            lr.setTargetType(1);
            likeRecordMapper.insert(lr);
            p.setLikeCount(p.getLikeCount() + 1);
        }
        updateById(p);
    }

    @Override
    public PageResult<PostVO> getPosts(int pageNum, int pageSize, Long currentUserId) {
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Post::getStatus, 1).orderByDesc(Post::getCreatedAt);
        Page<Post> page = page(new Page<>(pageNum, pageSize), wrapper);
        List<PostVO> list = page.getRecords().stream().map(p -> toPostVO(p, currentUserId)).collect(Collectors.toList());
        return new PageResult<>(page.getTotal(), pageNum, pageSize, list);
    }

    @Override
    public PageResult<PostVO> getUserPosts(Long userId, int pageNum, int pageSize, Long currentUserId) {
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Post::getUserId, userId).eq(Post::getStatus, 1).orderByDesc(Post::getCreatedAt);
        Page<Post> page = page(new Page<>(pageNum, pageSize), wrapper);
        List<PostVO> list = page.getRecords().stream().map(p -> toPostVO(p, currentUserId)).collect(Collectors.toList());
        return new PageResult<>(page.getTotal(), pageNum, pageSize, list);
    }

    @Override
    public void addPostComment(Long userId, Long postId, PostCommentDTO dto) {
        PostComment pc = new PostComment();
        pc.setPostId(postId);
        pc.setUserId(userId);
        pc.setContent(dto.getContent());
        pc.setParentId(dto.getParentId());
        pc.setLikeCount(0);
        pc.setStatus(1);
        postCommentMapper.insert(pc);
        Post p = getById(postId);
        if (p != null) {
            p.setCommentCount(p.getCommentCount() + 1);
            updateById(p);
        }
    }

    @Override
    public PageResult<PostComment> getPostComments(Long postId, int pageNum, int pageSize) {
        LambdaQueryWrapper<PostComment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PostComment::getPostId, postId).eq(PostComment::getStatus, 1).orderByDesc(PostComment::getCreatedAt);
        Page<PostComment> page = postCommentMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        page.getRecords().forEach(pc -> {
            User u = userMapper.selectById(pc.getUserId());
            if (u != null) {
                pc.setUsername(u.getNickname());
                pc.setAvatar(u.getAvatar());
            }
        });
        return new PageResult<>(page.getTotal(), pageNum, pageSize, page.getRecords());
    }

    private PostVO toPostVO(Post p, Long currentUserId) {
        PostVO vo = new PostVO();
        vo.setId(p.getId());
        vo.setUserId(p.getUserId());
        vo.setContent(p.getContent());
        vo.setMusicId(p.getMusicId());
        vo.setPlaylistId(p.getPlaylistId());
        vo.setLikeCount(p.getLikeCount());
        vo.setCommentCount(p.getCommentCount());
        vo.setCreatedAt(p.getCreatedAt());

        User u = userMapper.selectById(p.getUserId());
        if (u != null) {
            vo.setUsername(u.getNickname());
            vo.setAvatar(u.getAvatar());
        }

        if (p.getMusicId() != null) {
            Music m = musicMapper.selectById(p.getMusicId());
            if (m != null) {
                vo.setMusicTitle(m.getTitle());
                vo.setMusicArtist(m.getArtist());
                vo.setMusicCoverUrl(m.getCoverUrl());
            }
        }

        if (p.getPlaylistId() != null) {
            Playlist pl = playlistMapper.selectById(p.getPlaylistId());
            if (pl != null) vo.setPlaylistName(pl.getName());
        }

        if (currentUserId != null) {
            long liked = likeRecordMapper.selectCount(new LambdaQueryWrapper<LikeRecord>()
                    .eq(LikeRecord::getUserId, currentUserId).eq(LikeRecord::getTargetId, p.getId()).eq(LikeRecord::getTargetType, 1));
            vo.setLiked(liked > 0);
        } else {
            vo.setLiked(false);
        }
        return vo;
    }
}
