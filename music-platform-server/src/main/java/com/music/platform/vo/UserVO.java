package com.music.platform.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class UserVO {
    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String bio;
    private Integer role;
    private LocalDateTime createdAt;
    private Long playlistCount;
    private Long collectionCount;
}
