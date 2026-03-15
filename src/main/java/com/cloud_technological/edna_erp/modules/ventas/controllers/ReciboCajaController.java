package com.cloud_technological.edna_erp.modules.ventas.controllers;

import com.cloud_technological.edna_erp.modules.ventas.dto.recibocaja.CreateReciboCajaDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.recibocaja.ReciboCajaDetalleDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.recibocaja.ReciboCajaDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.recibocaja.ReciboCajaTableDto;
import com.cloud_technological.edna_erp.modules.ventas.services.ReciboCajaService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recibos-caja")
public class ReciboCajaController {

    @Autowired private ReciboCajaService reciboCajaService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<ReciboCajaTableDto>>> listar(
            @RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                reciboCajaService.listar(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ReciboCajaDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                reciboCajaService.obtenerPorId(id)));
    }

    @GetMapping("/{id}/detalle")
    public ResponseEntity<ApiResponse<List<ReciboCajaDetalleDto>>> listarDetalle(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                reciboCajaService.listarDetalle(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<ReciboCajaDto>> crear(
            @Valid @RequestBody CreateReciboCajaDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Recibo de caja creado", false,
                reciboCajaService.crear(dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        reciboCajaService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Recibo de caja eliminado", false, null));
    }
}
