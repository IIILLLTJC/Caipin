package com.enterprise.canteen.service;

import com.enterprise.canteen.vo.excel.ImportResultVO;
import org.springframework.web.multipart.MultipartFile;

public interface ExcelImportService {

    ImportResultVO importIngredients(MultipartFile file);

    ImportResultVO importDishes(MultipartFile file);

    ImportResultVO importDishIngredients(MultipartFile file);
}