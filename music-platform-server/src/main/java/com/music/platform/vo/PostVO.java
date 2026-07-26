package com.music.platform.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PostVO {
    private Long id;
    private Long userId;
    private String username;
    private String avatar;
    private String content;
    private Long musicId;
    private String musicTitle;
    private String musicArtist;
    private String musicCoverUrl;
    private Long playlistId;
    private String playlistName;
    private Integer likeCount;
    private Integer commentCount;
    private Boolean liked;
    private LocalDateTime createdAt;
}
