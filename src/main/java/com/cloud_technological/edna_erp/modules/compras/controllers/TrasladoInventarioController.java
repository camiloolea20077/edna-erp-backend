package com.cloud_technological.edna_erp.modules.compras.controllers;

import com.cloud_technological.edna_erp.modules.compras.dto.traslado.CreateTrasladoInventarioDto;
import com.cloud_technological.edna_erp.modules.compras.dto.traslado.TrasladoInventarioDto;
import com.cloud_technological.edna_erp.modules.compras.dto.traslado.TrasladoInventarioTableDto;
import com.cloud_technological.edna_erp.modules.compras.services.TrasladoInventarioService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/traslados-inventario")
public class TrasladoInventarioController {

    @Autowired private TrasladoInventarioService trasladoInventarioService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<TrasladoInventarioTableDto>>> listar(
            @RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                trasladoInventarioService.listar(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TrasladoInventarioDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                trasladoInventarioService.obtenerPorId(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<TrasladoInventarioDto>> crear(
            @Valid @RequestBody CreateTrasladoInventarioDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Traslado creado", false,
                trasladoInventarioService.crear(dto)));
    }

    @PostMapping("/aplicar/{id}")
    public ResponseEntity<ApiResponse<TrasladoInventarioDto>> aplicar(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Traslado aplicado", false,
                trasladoInventarioService.aplicar(id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        trasladoInventarioService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Traslado eliminado", false, null));
    }
}
