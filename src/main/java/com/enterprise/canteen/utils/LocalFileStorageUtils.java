package com.enterprise.canteen.utils;

import com.enterprise.canteen.common.exception.BusinessException;
import com.enterprise.canteen.common.result.ResultCode;
import com.enterprise.canteen.config.UploadProperties;
import com.enterprise.canteen.vo.upload.UploadFileVO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

public final class LocalFileStorageUtils {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    private LocalFileStorageUtils() {
    }

    public static UploadFileVO storeImage(MultipartFile file, UploadProperties uploadProperties) {
        validateImageFile(file, uploadProperties);
        try {
            Path dayDirectory = uploadProperties.getImageStoragePath().resolve(LocalDate.now().format(DATE_FORMATTER));
            Files.createDirectories(dayDirectory);
            String originalFileName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "image" : file.getOriginalFilename());
            String extension = getExtension(originalFileName);
            String storedFileName = UUID.randomUUID().toString().replace("-", "") + "." + extension;
            Path targetPath = dayDirectory.resolve(storedFileName).normalize();
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            String relativePath = uploadProperties.getImageSubDir() + "/" + LocalDate.now().format(DATE_FORMATTER) + "/" + storedFileName;
            return UploadFileVO.builder()
                    .originalFileName(originalFileName)
                    .storedFileName(storedFileName)
                    .fileUrl(uploadProperties.getNormalizedAccessUrlPrefix() + relativePath.replace("\\", "/"))
                    .filePath(targetPath.toAbsolutePath().toString())
                    .success(Boolean.TRUE)
                    .message("upload success")
                    .build();
        } catch (IOException exception) {
            throw new BusinessException(ResultCode.INTERNAL_ERROR.getCode(), "failed to store image file");
        }
    }

    public static void validateImageFile(MultipartFile file, UploadProperties uploadProperties) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "image file cannot be empty");
        }
        String originalFileName = file.getOriginalFilename();
        if (!StringUtils.hasText(originalFileName) || !originalFileName.contains(".")) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "invalid image file name");
        }
        String extension = getExtension(originalFileName);
        Set<String> allowedExtensions = uploadProperties.getAllowedImageExtensions().stream()
                .map(value -> value.toLowerCase(Locale.ROOT))
                .collect(java.util.stream.Collectors.toSet());
        if (!allowedExtensions.contains(extension)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "unsupported image type");
        }
        String contentType = file.getContentType();
        if (StringUtils.hasText(contentType) && !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "file content type is not image");
        }
    }

    private static String getExtension(String originalFileName) {
        return originalFileName.substring(originalFileName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }
}