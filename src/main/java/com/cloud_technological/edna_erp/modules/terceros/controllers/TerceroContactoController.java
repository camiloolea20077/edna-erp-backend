package com.cloud_technological.edna_erp.modules.terceros.controllers;

import com.cloud_technological.edna_erp.modules.terceros.dto.contacto.CreateTerceroContactoDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.contacto.TerceroContactoDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.contacto.UpdateTerceroContactoDto;
import com.cloud_technological.edna_erp.modules.terceros.services.TerceroContactoService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/terceros/{terceroId}/contactos")
public class TerceroContactoController {

    @Autowired private TerceroContactoService contactoService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<TerceroContactoDto>>> listar(@PathVariable Long terceroId) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, contactoService.listarPorTercero(terceroId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TerceroContactoDto>> obtenerPorId(@PathVariable Long terceroId, @PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, contactoService.obtenerPorId(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<TerceroContactoDto>> crear(@PathVariable Long terceroId, @Valid @RequestBody CreateTerceroContactoDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Contacto creado", false, contactoService.crear(terceroId, dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TerceroContactoDto>> actualizar(@PathVariable Long terceroId, @PathVariable Long id, @RequestBody UpdateTerceroContactoDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Contacto actualizado", false, contactoService.actualizar(id, terceroId, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long terceroId, @PathVariable Long id) {
        contactoService.eliminar(id, terceroId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Contacto eliminado", false, null));
    }
}
