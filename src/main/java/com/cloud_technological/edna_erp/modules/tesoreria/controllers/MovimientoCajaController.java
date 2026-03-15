package com.cloud_technological.edna_erp.modules.tesoreria.controllers;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.movimientocaja.CreateMovimientoCajaDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.movimientocaja.MovimientoCajaTableDto;
import com.cloud_technological.edna_erp.modules.tesoreria.services.MovimientoCajaService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/movimientos-caja")
public class MovimientoCajaController {

    @Autowired private MovimientoCajaService movimientoCajaService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<MovimientoCajaTableDto>>> listar(
            @RequestBody PageableDto<?> pageable,
            @RequestParam Long aperturaId) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                movimientoCajaService.listar(pageable, aperturaId)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<Void>> crear(
            @Valid @RequestBody CreateMovimientoCajaDto dto) {
        movimientoCajaService.crear(dto);
        return ResponseEntity.ok(new ApiResponse<>(201, "Movimiento de caja creado", false, null));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        movimientoCajaService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Movimiento de caja eliminado", false, null));
    }
}
