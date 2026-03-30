package com.enterprise.canteen.controller;

import com.enterprise.canteen.common.auth.PermissionConstants;
import com.enterprise.canteen.common.auth.RequirePermission;
import com.enterprise.canteen.common.result.Result;
import com.enterprise.canteen.service.UploadService;
import com.enterprise.canteen.vo.upload.UploadFileVO;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/upload")
@RequirePermission(PermissionConstants.UPLOAD_IMAGE)
public class UploadController {

    private final UploadService uploadService;

    @PostMapping("/image")
    public Result<UploadFileVO> uploadImage(@RequestParam("file") MultipartFile file) {
        return Result.success(uploadService.uploadImage(file));
    }

    @PostMapping("/images")
    public Result<List<UploadFileVO>> uploadImages(@RequestParam("files") MultipartFile[] files) {
        return Result.success(uploadService.uploadImages(files));
    }
}