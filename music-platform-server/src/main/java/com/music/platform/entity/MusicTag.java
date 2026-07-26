package com.music.platform.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("music_tag")
public class MusicTag {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long musicId;
    private Long tagId;
}
