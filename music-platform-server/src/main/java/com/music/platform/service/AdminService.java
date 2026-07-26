package com.music.platform.service;

import com.music.platform.common.utils.JwtUtil;
import com.music.platform.entity.*;
import com.music.platform.mapper.*;
import com.music.platform.vo.StatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserMapper userMapper;
    private final MusicMapper musicMapper;
    private final CommentMapper commentMapper;
    private final PostMapper postMapper;
    private final ReportMapper reportMapper;

    public StatsVO getStats() {
        StatsVO vo = new StatsVO();
        vo.setUserCount(userMapper.selectCount(null));
        vo.setMusicCount(musicMapper.selectCount(null));
        vo.setPlayCount(musicMapper.selectList(null).stream().mapToInt(m -> m.getPlayCount() != null ? m.getPlayCount() : 0).sum());
        vo.setCollectCount(musicMapper.selectList(null).stream().mapToInt(m -> m.getCollectCount() != null ? m.getCollectCount() : 0).sum());
        vo.setCommentCount(commentMapper.selectCount(null));
        vo.setPostCount(postMapper.selectCount(null));
        vo.setPendingMusicCount(musicMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Music>().eq(Music::getStatus, 0)
        ));
        vo.setPendingReportCount(reportMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Report>().eq(Report::getStatus, 0)
        ));
        return vo;
    }
}
