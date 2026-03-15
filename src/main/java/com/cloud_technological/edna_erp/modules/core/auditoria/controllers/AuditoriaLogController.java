package com.cloud_technological.edna_erp.modules.core.auditoria.controllers;

import com.cloud_technological.edna_erp.modules.core.auditoria.dto.AuditoriaLogTableDto;
import com.cloud_technological.edna_erp.modules.core.auditoria.services.AuditoriaLogService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auditoria-log")
public class AuditoriaLogController {

    @Autowired private AuditoriaLogService auditoriaLogService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<AuditoriaLogTableDto>>> listar(
            @RequestBody PageableDto<?> pageable,
            @RequestParam(required = false) String tabla) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, auditoriaLogService.listar(pageable, tabla)));
    }
}
