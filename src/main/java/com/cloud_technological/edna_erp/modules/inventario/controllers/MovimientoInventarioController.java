package com.cloud_technological.edna_erp.modules.inventario.controllers;

import com.cloud_technological.edna_erp.modules.inventario.dto.movimiento.CreateMovimientoInventarioDto;
import com.cloud_technological.edna_erp.modules.inventario.dto.movimiento.MovimientoInventarioDto;
import com.cloud_technological.edna_erp.modules.inventario.dto.movimiento.MovimientoInventarioTableDto;
import com.cloud_technological.edna_erp.modules.inventario.services.MovimientoInventarioService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/movimientos-inventario")
public class MovimientoInventarioController {

    @Autowired private MovimientoInventarioService movimientoService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<MovimientoInventarioTableDto>>> listar(
            @RequestBody PageableDto<?> pageable,
            @RequestParam(required = false) Long productoId) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, movimientoService.listar(pageable, productoId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MovimientoInventarioDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, movimientoService.obtenerPorId(id)));
    }

    @PostMapping("/registrar")
    public ResponseEntity<ApiResponse<MovimientoInventarioDto>> registrar(@Valid @RequestBody CreateMovimientoInventarioDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Movimiento registrado", false, movimientoService.registrar(dto)));
    }
}
