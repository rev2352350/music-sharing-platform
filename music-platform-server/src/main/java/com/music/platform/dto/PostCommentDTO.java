package com.music.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PostCommentDTO {
    @NotBlank(message = "Comment content is required")
    @Size(max = 1000, message = "Comment max 1000 characters")
    private String content;
    private Long parentId;
}
