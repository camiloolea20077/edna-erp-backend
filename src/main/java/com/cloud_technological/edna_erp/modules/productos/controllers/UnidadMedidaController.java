package com.cloud_technological.edna_erp.modules.productos.controllers;

import com.cloud_technological.edna_erp.modules.productos.dto.unidad.CreateUnidadMedidaDto;
import com.cloud_technological.edna_erp.modules.productos.dto.unidad.UnidadMedidaDto;
import com.cloud_technological.edna_erp.modules.productos.dto.unidad.UnidadMedidaTableDto;
import com.cloud_technological.edna_erp.modules.productos.dto.unidad.UpdateUnidadMedidaDto;
import com.cloud_technological.edna_erp.modules.productos.services.UnidadMedidaService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/unidades-medida")
public class UnidadMedidaController {

    @Autowired private UnidadMedidaService unidadMedidaService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<UnidadMedidaTableDto>>> listar(
            @RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, unidadMedidaService.listar(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UnidadMedidaDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, unidadMedidaService.obtenerPorId(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<UnidadMedidaDto>> crear(@Valid @RequestBody CreateUnidadMedidaDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Unidad de medida creada", false, unidadMedidaService.crear(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UnidadMedidaDto>> actualizar(
            @PathVariable Long id, @RequestBody UpdateUnidadMedidaDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Unidad de medida actualizada", false, unidadMedidaService.actualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        unidadMedidaService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Unidad de medida eliminada", false, null));
    }
}
