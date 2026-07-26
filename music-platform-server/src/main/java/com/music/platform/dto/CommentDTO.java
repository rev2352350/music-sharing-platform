package com.music.platform.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CommentDTO {
    @NotNull(message = "Music ID is required")
    private Long musicId;
    @Size(max = 1000, message = "Comment max 1000 characters")
    private String content;
    private Long parentId;
}
