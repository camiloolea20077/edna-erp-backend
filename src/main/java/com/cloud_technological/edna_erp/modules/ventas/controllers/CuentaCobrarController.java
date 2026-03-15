package com.cloud_technological.edna_erp.modules.ventas.controllers;

import com.cloud_technological.edna_erp.modules.ventas.dto.cuentacobrar.CuentaCobrarDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.cuentacobrar.CuentaCobrarTableDto;
import com.cloud_technological.edna_erp.modules.ventas.services.CuentaCobrarService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cuentas-cobrar")
public class CuentaCobrarController {

    @Autowired private CuentaCobrarService cuentaCobrarService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<CuentaCobrarTableDto>>> listar(
            @RequestBody PageableDto<?> pageable,
            @RequestParam(required = false) Long terceroId) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                cuentaCobrarService.listar(pageable, terceroId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CuentaCobrarDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                cuentaCobrarService.obtenerPorId(id)));
    }
}
