package com.cloud_technological.edna_erp.modules.inventario.controllers;

import com.cloud_technological.edna_erp.modules.inventario.dto.bodega.BodegaDto;
import com.cloud_technological.edna_erp.modules.inventario.dto.bodega.BodegaTableDto;
import com.cloud_technological.edna_erp.modules.inventario.dto.bodega.CreateBodegaDto;
import com.cloud_technological.edna_erp.modules.inventario.dto.bodega.UpdateBodegaDto;
import com.cloud_technological.edna_erp.modules.inventario.services.BodegaService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bodegas")
public class BodegaController {

    @Autowired private BodegaService bodegaService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<BodegaTableDto>>> listar(
            @RequestBody PageableDto<?> pageable,
            @RequestParam(required = false) Long sedeId) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, bodegaService.listar(pageable, sedeId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BodegaDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, bodegaService.obtenerPorId(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<BodegaDto>> crear(@Valid @RequestBody CreateBodegaDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Bodega creada", false, bodegaService.crear(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BodegaDto>> actualizar(@PathVariable Long id, @Valid @RequestBody UpdateBodegaDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Bodega actualizada", false, bodegaService.actualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        bodegaService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Bodega eliminada", false, null));
    }
}
