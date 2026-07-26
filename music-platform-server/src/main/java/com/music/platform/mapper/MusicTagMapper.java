package com.music.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.music.platform.entity.MusicTag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MusicTagMapper extends BaseMapper<MusicTag> {

    @Select("SELECT tag_id FROM music_tag WHERE music_id = #{musicId}")
    List<Long> selectTagIdsByMusicId(@Param("musicId") Long musicId);
}
