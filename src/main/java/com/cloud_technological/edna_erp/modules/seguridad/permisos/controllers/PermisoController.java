package com.cloud_technological.edna_erp.modules.seguridad.permisos.controllers;

import com.cloud_technological.edna_erp.modules.seguridad.permisos.dto.CreatePermisoDto;
import com.cloud_technological.edna_erp.modules.seguridad.permisos.dto.PermisoDto;
import com.cloud_technological.edna_erp.modules.seguridad.permisos.dto.PermisoTableDto;
import com.cloud_technological.edna_erp.modules.seguridad.permisos.dto.UpdatePermisoDto;
import com.cloud_technological.edna_erp.modules.seguridad.permisos.services.PermisoService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/permisos")
public class PermisoController {

    @Autowired private PermisoService permisoService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<PermisoTableDto>>> listar(
            @RequestBody PageableDto<?> pageable,
            @RequestParam(required = false) Long moduloId) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, permisoService.listar(pageable, moduloId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PermisoDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, permisoService.obtenerPorId(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<PermisoDto>> crear(@Valid @RequestBody CreatePermisoDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Permiso creado", false, permisoService.crear(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PermisoDto>> actualizar(@PathVariable Long id, @Valid @RequestBody UpdatePermisoDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Permiso actualizado", false, permisoService.actualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        permisoService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Permiso eliminado", false, null));
    }
}
