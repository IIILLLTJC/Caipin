package com.enterprise.canteen.controller;

import com.enterprise.canteen.common.auth.PermissionConstants;
import com.enterprise.canteen.common.auth.RequirePermission;
import com.enterprise.canteen.service.ExcelExportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/export")
@RequirePermission(PermissionConstants.EXPORT_VIEW)
public class ExportController {

    private static final MediaType EXCEL_MEDIA_TYPE = MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final ExcelExportService excelExportService;

    @GetMapping("/dishes")
    public ResponseEntity<byte[]> exportDishes() {
        return buildExcelResponse("dishes.xlsx", excelExportService.exportDishes());
    }

    @GetMapping("/ingredients")
    public ResponseEntity<byte[]> exportIngredients() {
        return buildExcelResponse("ingredients.xlsx", excelExportService.exportIngredients());
    }

    @GetMapping("/dish-ingredients")
    public ResponseEntity<byte[]> exportDishIngredients() {
        return buildExcelResponse("dish-ingredients.xlsx", excelExportService.exportDishIngredients());
    }

    @GetMapping("/dish-nutrition")
    public ResponseEntity<byte[]> exportDishNutrition() {
        return buildExcelResponse("dish-nutrition.xlsx", excelExportService.exportDishNutrition());
    }

    private ResponseEntity<byte[]> buildExcelResponse(String filename, byte[] content) {
        return ResponseEntity.ok()
                .contentType(EXCEL_MEDIA_TYPE)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(filename).build().toString())
                .body(content);
    }
}