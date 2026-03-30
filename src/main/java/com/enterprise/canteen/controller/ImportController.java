package com.enterprise.canteen.controller;

import com.enterprise.canteen.common.auth.PermissionConstants;
import com.enterprise.canteen.common.auth.RequirePermission;
import com.enterprise.canteen.common.result.Result;
import com.enterprise.canteen.service.ExcelImportService;
import com.enterprise.canteen.vo.excel.ImportResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/import")
@RequirePermission(PermissionConstants.IMPORT_EXECUTE)
public class ImportController {

    private final ExcelImportService excelImportService;

    @PostMapping("/ingredients")
    public Result<ImportResultVO> importIngredients(@RequestParam("file") MultipartFile file) {
        return Result.success(excelImportService.importIngredients(file));
    }

    @PostMapping("/dishes")
    public Result<ImportResultVO> importDishes(@RequestParam("file") MultipartFile file) {
        return Result.success(excelImportService.importDishes(file));
    }

    @PostMapping("/dish-ingredients")
    public Result<ImportResultVO> importDishIngredients(@RequestParam("file") MultipartFile file) {
        return Result.success(excelImportService.importDishIngredients(file));
    }
}