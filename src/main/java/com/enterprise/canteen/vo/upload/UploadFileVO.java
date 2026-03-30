package com.enterprise.canteen.vo.upload;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UploadFileVO {

    private String originalFileName;

    private String storedFileName;

    private String fileUrl;

    private String filePath;

    private Boolean success;

    private String message;
}