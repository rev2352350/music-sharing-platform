package com.music.platform.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class MusicVO {
    private Long id;
    private String title;
    private String artist;
    private String album;
    private Long categoryId;
    private String categoryName;
    private String language;
    private LocalDate releaseDate;
    private Integer duration;
    private String coverUrl;
    private String fileUrl;
    private String description;
    private String lyrics;
    private Long uploaderId;
    private String uploaderName;
    private String recommender;
    private Integer playCount;
    private Integer collectCount;
    private BigDecimal avgScore;
    private Integer scoreCount;
    private LocalDateTime createdAt;
    private List<String> tags;
    private Boolean collected;
    private Integer myScore;
}
