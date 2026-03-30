package com.enterprise.canteen.service;

import com.enterprise.canteen.vo.upload.UploadFileVO;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface UploadService {

    UploadFileVO uploadImage(MultipartFile file);

    List<UploadFileVO> uploadImages(MultipartFile[] files);
}