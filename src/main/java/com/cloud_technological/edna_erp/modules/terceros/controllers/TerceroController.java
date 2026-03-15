package com.cloud_technological.edna_erp.modules.terceros.controllers;

import com.cloud_technological.edna_erp.modules.terceros.dto.tercero.CreateTerceroDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.tercero.TerceroDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.tercero.TerceroTableDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.tercero.UpdateTerceroDto;
import com.cloud_technological.edna_erp.modules.terceros.services.TerceroService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/terceros")
public class TerceroController {

    @Autowired private TerceroService terceroService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<TerceroTableDto>>> listar(
            @RequestBody PageableDto<?> pageable,
            @RequestParam(required = false) Long tipoTerceroId) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, terceroService.listar(pageable, tipoTerceroId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TerceroDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, terceroService.obtenerPorId(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<TerceroDto>> crear(@Valid @RequestBody CreateTerceroDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Tercero creado", false, terceroService.crear(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TerceroDto>> actualizar(@PathVariable Long id, @RequestBody UpdateTerceroDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Tercero actualizado", false, terceroService.actualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        terceroService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Tercero eliminado", false, null));
    }
}
