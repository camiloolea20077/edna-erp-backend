package com.cloud_technological.edna_erp.modules.tesoreria.controllers;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.caja.CajaDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.caja.CajaTableDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.caja.CreateCajaDto;
import com.cloud_technological.edna_erp.modules.tesoreria.services.CajaService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cajas")
public class CajaController {

    @Autowired private CajaService cajaService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<CajaTableDto>>> listar(
            @RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                cajaService.listar(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CajaDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                cajaService.obtenerPorId(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<CajaDto>> crear(
            @Valid @RequestBody CreateCajaDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Caja creada", false,
                cajaService.crear(dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        cajaService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Caja eliminada", false, null));
    }
}
