package com.music.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MusicUploadDTO {
    @NotBlank(message = "Song title is required")
    private String title;
    @NotBlank(message = "Artist is required")
    private String artist;
    private String album;
    private Long categoryId;
    private String language;
    private String releaseDate;
    private Integer duration;
    private String description;
    private String lyrics;
    private String recommender;
    private String tagIds;
    private Boolean shareToPost = true;
}
