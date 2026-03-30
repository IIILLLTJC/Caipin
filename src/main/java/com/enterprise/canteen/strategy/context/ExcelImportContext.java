package com.enterprise.canteen.strategy.context;

import lombok.Builder;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
@Builder
public class ExcelImportContext {

    private MultipartFile file;
}