package com.music.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.platform.common.exception.BusinessException;
import com.music.platform.common.result.PageResult;
import com.music.platform.dto.CommentDTO;
import com.music.platform.entity.Comment;
import com.music.platform.entity.LikeRecord;
import com.music.platform.entity.Music;
import com.music.platform.entity.Notification;
import com.music.platform.entity.User;
import com.music.platform.mapper.CommentMapper;
import com.music.platform.mapper.LikeRecordMapper;
import com.music.platform.mapper.MusicMapper;
import com.music.platform.mapper.NotificationMapper;
import com.music.platform.mapper.UserMapper;
import com.music.platform.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    private final LikeRecordMapper likeRecordMapper;
    private final UserMapper userMapper;
    private final MusicMapper musicMapper;
    private final NotificationMapper notificationMapper;

    @Override
    public void addComment(Long userId, CommentDTO dto) {
        Comment c = new Comment();
        c.setUserId(userId);
        c.setMusicId(dto.getMusicId());
        c.setContent(dto.getContent());
        c.setParentId(dto.getParentId());
        c.setLikeCount(0);
        c.setStatus(1);
        save(c);

        Music m = musicMapper.selectById(dto.getMusicId());
        if (m != null && !m.getUploaderId().equals(userId)) {
            User u = userMapper.selectById(userId);
            String preview = dto.getContent().length() > 50 ? dto.getContent().substring(0, 50) + "..." : dto.getContent();
            Notification n = new Notification();
            n.setUserId(m.getUploaderId());
            n.setType(1);
            n.setFromUserId(userId);
            n.setTargetId(c.getId());
            n.setContent((u != null ? u.getNickname() : "Someone") + " commented on \"" + m.getTitle() + "\": " + preview);
            notificationMapper.insert(n);
        }
    }

    @Override
    public void deleteComment(Long userId, Long commentId) {
        Comment c = getById(commentId);
        if (c == null) throw new BusinessException("Comment not found");
        if (!c.getUserId().equals(userId)) throw new BusinessException("No permission to delete");
        removeById(commentId);
    }

    @Override
    public PageResult<Comment> getMusicComments(Long musicId, int pageNum, int pageSize) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getMusicId, musicId).eq(Comment::getStatus, 1).orderByDesc(Comment::getCreatedAt);
        Page<Comment> page = page(new Page<>(pageNum, pageSize), wrapper);
        page.getRecords().forEach(c -> {
            User u = userMapper.selectById(c.getUserId());
            if (u != null) {
                c.setUsername(u.getNickname());
                c.setAvatar(u.getAvatar());
            }
        });
        return new PageResult<>(page.getTotal(), pageNum, pageSize, page.getRecords());
    }

    @Override
    public void likeComment(Long userId, Long commentId) {
        LikeRecord existing = likeRecordMapper.selectOne(new LambdaQueryWrapper<LikeRecord>()
                .eq(LikeRecord::getUserId, userId).eq(LikeRecord::getTargetId, commentId).eq(LikeRecord::getTargetType, 2));
        Comment c = getById(commentId);
        if (c == null) throw new BusinessException("Comment not found");
        if (existing != null) {
            likeRecordMapper.deleteById(existing.getId());
            c.setLikeCount(Math.max(0, c.getLikeCount() - 1));
        } else {
            LikeRecord lr = new LikeRecord();
            lr.setUserId(userId);
            lr.setTargetId(commentId);
            lr.setTargetType(2);
            likeRecordMapper.insert(lr);
            c.setLikeCount(c.getLikeCount() + 1);
        }
        updateById(c);
    }

    @Override
    public PageResult<Comment> getUserComments(Long userId, int pageNum, int pageSize) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getUserId, userId).eq(Comment::getStatus, 1).orderByDesc(Comment::getCreatedAt);
        Page<Comment> page = page(new Page<>(pageNum, pageSize), wrapper);
        page.getRecords().forEach(c -> {
            User u = userMapper.selectById(c.getUserId());
            if (u != null) {
                c.setUsername(u.getNickname());
                c.setAvatar(u.getAvatar());
            }
        });
        return new PageResult<>(page.getTotal(), pageNum, pageSize, page.getRecords());
    }
}
