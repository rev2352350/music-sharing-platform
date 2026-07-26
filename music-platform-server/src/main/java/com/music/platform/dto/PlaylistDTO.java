package com.music.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PlaylistDTO {
    @NotBlank(message = "Playlist name is required")
    @Size(max = 100, message = "Playlist name max 100 characters")
    private String name;
    @Size(max = 500, message = "Description max 500 characters")
    private String description;
    private Integer isPublic;
}
