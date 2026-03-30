package com.enterprise.canteen.config;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.upload")
public class UploadProperties {

    private String baseDir = "uploads";

    private String imageSubDir = "images";

    private String accessUrlPrefix = "/uploads/";

    private List<String> allowedImageExtensions = new ArrayList<>(List.of("jpg", "jpeg", "png", "gif", "bmp", "webp"));

    public String getNormalizedAccessUrlPrefix() {
        String prefix = accessUrlPrefix == null || accessUrlPrefix.isBlank() ? "/uploads/" : accessUrlPrefix.trim();
        if (!prefix.startsWith("/")) {
            prefix = "/" + prefix;
        }
        if (!prefix.endsWith("/")) {
            prefix = prefix + "/";
        }
        return prefix;
    }

    public Path getBaseStoragePath() {
        return Paths.get(baseDir).toAbsolutePath().normalize();
    }

    public Path getImageStoragePath() {
        return getBaseStoragePath().resolve(imageSubDir).normalize();
    }
}