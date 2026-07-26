package com.music.platform.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "upload")
public class UploadConfig {
    private long audioMaxSize;
    private long imageMaxSize;
    private String audioAllowedTypes;
    private String imageAllowedTypes;
    private String localStoragePath;
}
