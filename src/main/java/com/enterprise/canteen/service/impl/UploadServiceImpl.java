package com.enterprise.canteen.service.impl;

import com.enterprise.canteen.common.exception.BusinessException;
import com.enterprise.canteen.common.result.ResultCode;
import com.enterprise.canteen.config.UploadProperties;
import com.enterprise.canteen.service.UploadService;
import com.enterprise.canteen.utils.LocalFileStorageUtils;
import com.enterprise.canteen.vo.upload.UploadFileVO;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class UploadServiceImpl implements UploadService {

    private final UploadProperties uploadProperties;

    @Override
    public UploadFileVO uploadImage(MultipartFile file) {
        return LocalFileStorageUtils.storeImage(file, uploadProperties);
    }

    @Override
    public List<UploadFileVO> uploadImages(MultipartFile[] files) {
        if (files == null || files.length == 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "image files cannot be empty");
        }
        List<UploadFileVO> results = new ArrayList<>();
        for (MultipartFile file : files) {
            try {
                results.add(LocalFileStorageUtils.storeImage(file, uploadProperties));
            } catch (BusinessException exception) {
                results.add(UploadFileVO.builder()
                        .originalFileName(file == null ? null : file.getOriginalFilename())
                        .success(Boolean.FALSE)
                        .message(exception.getMessage())
                        .build());
            } catch (Exception exception) {
                results.add(UploadFileVO.builder()
                        .originalFileName(file == null ? null : file.getOriginalFilename())
                        .success(Boolean.FALSE)
                        .message("upload failed")
                        .build());
            }
        }
        return results;
    }
}