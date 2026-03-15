package com.cloud_technological.edna_erp.modules.seguridad.modulos.controllers;

import com.cloud_technological.edna_erp.modules.seguridad.modulos.dto.CreateModuloDto;
import com.cloud_technological.edna_erp.modules.seguridad.modulos.dto.ModuloDto;
import com.cloud_technological.edna_erp.modules.seguridad.modulos.dto.ModuloTableDto;
import com.cloud_technological.edna_erp.modules.seguridad.modulos.dto.UpdateModuloDto;
import com.cloud_technological.edna_erp.modules.seguridad.modulos.services.ModuloService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/modulos")
public class ModuloController {

    @Autowired private ModuloService moduloService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<ModuloTableDto>>> listar(@RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, moduloService.listar(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ModuloDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, moduloService.obtenerPorId(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<ModuloDto>> crear(@Valid @RequestBody CreateModuloDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Módulo creado", false, moduloService.crear(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ModuloDto>> actualizar(@PathVariable Long id, @Valid @RequestBody UpdateModuloDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Módulo actualizado", false, moduloService.actualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        moduloService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Módulo eliminado", false, null));
    }
}
