package com.cloud_technological.edna_erp.modules.terceros.controllers;

import com.cloud_technological.edna_erp.modules.terceros.dto.tercerobancos.CreateTerceroBancoDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.tercerobancos.TerceroBancoDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.tercerobancos.UpdateTerceroBancoDto;
import com.cloud_technological.edna_erp.modules.terceros.services.TerceroBancoService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/terceros/{terceroId}/bancos")
public class TerceroBancoController {

    @Autowired private TerceroBancoService terceroBancoService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<TerceroBancoDto>>> listar(@PathVariable Long terceroId) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, terceroBancoService.listarPorTercero(terceroId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TerceroBancoDto>> obtenerPorId(@PathVariable Long terceroId, @PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, terceroBancoService.obtenerPorId(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<TerceroBancoDto>> crear(@PathVariable Long terceroId, @Valid @RequestBody CreateTerceroBancoDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Cuenta bancaria creada", false, terceroBancoService.crear(terceroId, dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TerceroBancoDto>> actualizar(@PathVariable Long terceroId, @PathVariable Long id, @RequestBody UpdateTerceroBancoDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Cuenta bancaria actualizada", false, terceroBancoService.actualizar(id, terceroId, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long terceroId, @PathVariable Long id) {
        terceroBancoService.eliminar(id, terceroId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Cuenta bancaria eliminada", false, null));
    }
}
