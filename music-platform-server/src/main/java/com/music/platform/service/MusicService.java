package com.music.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.platform.common.result.PageResult;
import com.music.platform.dto.MusicUploadDTO;
import com.music.platform.entity.Music;
import com.music.platform.vo.MusicVO;

import java.util.List;

public interface MusicService extends IService<Music> {
    Long uploadMusic(MusicUploadDTO dto, String fileUrl, String coverUrl);
    MusicVO getMusicDetail(Long id);
    PageResult<MusicVO> searchMusic(String keyword, Long categoryId, String tag, String recommender, String sort, int pageNum, int pageSize);
    void updateMusic(Long id, MusicUploadDTO dto);
    void deleteMusic(Long id);
    void incrementPlayCount(Long id);
    List<MusicVO> getHotMusic(int limit);
    List<MusicVO> getNewMusic(int limit);
    List<MusicVO> getByCategory(Long categoryId, int limit);
    List<MusicVO> getPersonalRecommend(Long userId, int limit);
    List<MusicVO> getRelatedMusic(Long musicId, int limit);
    PageResult<MusicVO> getPendingMusic(int pageNum, int pageSize);
    void auditMusic(Long id, Integer status);
    PageResult<MusicVO> getUserUploadedMusic(Long userId, int pageNum, int pageSize);
}
