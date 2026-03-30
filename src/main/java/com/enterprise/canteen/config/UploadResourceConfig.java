package com.enterprise.canteen.config;

import java.io.IOException;
import java.nio.file.Files;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(UploadProperties.class)
public class UploadResourceConfig implements WebMvcConfigurer {

    private final UploadProperties uploadProperties;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        ensureUploadDirectories();
        registry.addResourceHandler(uploadProperties.getNormalizedAccessUrlPrefix() + "**")
                .addResourceLocations(uploadProperties.getBaseStoragePath().toUri().toString());
    }

    private void ensureUploadDirectories() {
        try {
            Files.createDirectories(uploadProperties.getBaseStoragePath());
            Files.createDirectories(uploadProperties.getImageStoragePath());
        } catch (IOException exception) {
            throw new IllegalStateException("failed to initialize upload directory", exception);
        }
    }
}