package com.music.platform.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("play_record")
public class PlayRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long musicId;
    private Integer playDuration;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
