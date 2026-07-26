package com.music.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.music.platform.entity.Music;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface MusicMapper extends BaseMapper<Music> {

    @Update("UPDATE music SET play_count = play_count + 1 WHERE id = #{id} AND deleted = 0")
    int incrementPlayCount(@Param("id") Long id);

    @Update("UPDATE music SET collect_count = collect_count + #{delta} WHERE id = #{id} AND deleted = 0")
    int updateCollectCount(@Param("id") Long id, @Param("delta") int delta);
}
