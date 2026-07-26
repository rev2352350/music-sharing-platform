package com.music.platform.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("playlist_music")
public class PlaylistMusic {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long playlistId;
    private Long musicId;
    private Integer sortOrder;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
