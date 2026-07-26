package com.music.platform.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PlaylistVO {
    private Long id;
    private Long userId;
    private String username;
    private String name;
    private String description;
    private String coverUrl;
    private Integer isPublic;
    private Integer musicCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<MusicVO> musics;
}
