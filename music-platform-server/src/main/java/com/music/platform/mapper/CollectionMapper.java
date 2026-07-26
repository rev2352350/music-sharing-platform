package com.music.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.music.platform.entity.UserCollection;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CollectionMapper extends BaseMapper<UserCollection> {
}
