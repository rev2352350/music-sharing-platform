package com.music.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PostDTO {
    @NotBlank(message = "content required")
    @Size(max = 2000, message = "content max 2000")
    private String content;
    private Long musicId;
    private Long playlistId;
}
