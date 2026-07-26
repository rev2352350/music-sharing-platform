package com.music.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterDTO {
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username length must be 3-50")
    private String username;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 100, message = "Password length must be 6-100")
    private String password;

    @NotBlank(message = "Nickname is required")
    @Size(min = 1, max = 50, message = "Nickname length must be 1-50")
    private String nickname;
}
