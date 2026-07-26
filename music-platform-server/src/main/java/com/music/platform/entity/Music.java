package com.music.platform.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("music")
public class Music {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String artist;
    private String album;
    private Long categoryId;
    private String language;
    private LocalDate releaseDate;
    private Integer duration;
    private String coverUrl;
    private String fileUrl;
    private String description;
    private String lyrics;
    private Long uploaderId;
    private String recommender;
    private Integer playCount;
    private Integer collectCount;
    private BigDecimal avgScore;
    private Integer scoreCount;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String categoryName;
    @TableField(exist = false)
    private String uploaderName;
}
