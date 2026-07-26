package com.music.platform.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserUpdateDTO {
    @Size(min = 1, max = 50, message = "nickname 1-50")
    private String nickname;
    @Size(max = 500, message = "bio max 500")
    private String bio;
}
