package com.cloud_technological.edna_erp.modules.tesoreria.controllers;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.cuentapagar.CuentaPagarDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.cuentapagar.CuentaPagarTableDto;
import com.cloud_technological.edna_erp.modules.tesoreria.services.CuentaPagarService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cuentas-pagar")
public class CuentaPagarController {

    @Autowired private CuentaPagarService cuentaPagarService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<CuentaPagarTableDto>>> listar(
            @RequestBody PageableDto<?> pageable,
            @RequestParam(required = false) Long terceroId) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                cuentaPagarService.listar(pageable, terceroId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CuentaPagarDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                cuentaPagarService.obtenerPorId(id)));
    }
}
