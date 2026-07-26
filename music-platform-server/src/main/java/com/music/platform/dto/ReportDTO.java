package com.music.platform.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ReportDTO {
    @NotNull(message = "Target ID is required")
    private Long targetId;
    @NotNull(message = "Target type is required")
    private Integer targetType;
    @NotNull(message = "Report reason is required")
    private Integer reason;
    @Size(max = 500, message = "Description max 500 characters")
    private String description;
}
