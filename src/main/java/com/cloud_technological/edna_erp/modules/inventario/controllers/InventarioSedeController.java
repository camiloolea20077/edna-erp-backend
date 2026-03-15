package com.cloud_technological.edna_erp.modules.inventario.controllers;

import com.cloud_technological.edna_erp.modules.inventario.dto.inventariosede.InventarioSedeDto;
import com.cloud_technological.edna_erp.modules.inventario.dto.inventariosede.InventarioSedeTableDto;
import com.cloud_technological.edna_erp.modules.inventario.services.InventarioSedeService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventario-sede")
public class InventarioSedeController {

    @Autowired private InventarioSedeService inventarioService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<InventarioSedeTableDto>>> listar(
            @RequestBody PageableDto<?> pageable,
            @RequestParam(required = false) Long sedeId,
            @RequestParam(required = false) Long bodegaId) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, inventarioService.listar(pageable, sedeId, bodegaId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InventarioSedeDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, inventarioService.obtenerPorId(id)));
    }
}
