package com.music.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.platform.common.result.PageResult;
import com.music.platform.entity.UserCollection;
import com.music.platform.vo.MusicVO;

public interface CollectionService extends IService<UserCollection> {
    void collect(Long userId, Long musicId);
    void uncollect(Long userId, Long musicId);
    boolean isCollected(Long userId, Long musicId);
    PageResult<MusicVO> getUserCollections(Long userId, int pageNum, int pageSize);
}
