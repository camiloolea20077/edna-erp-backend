package com.cloud_technological.edna_erp.modules.seguridad.roles.controllers;

import com.cloud_technological.edna_erp.modules.seguridad.roles.dto.rol.CreateRolDto;
import com.cloud_technological.edna_erp.modules.seguridad.roles.dto.rol.RolDto;
import com.cloud_technological.edna_erp.modules.seguridad.roles.dto.rol.RolTableDto;
import com.cloud_technological.edna_erp.modules.seguridad.roles.dto.rol.UpdateRolDto;
import com.cloud_technological.edna_erp.modules.seguridad.roles.services.RolService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/roles")
public class RolController {

    @Autowired private RolService rolService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<RolTableDto>>> listar(@RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, rolService.listar(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RolDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, rolService.obtenerPorId(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<RolDto>> crear(@Valid @RequestBody CreateRolDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Rol creado", false, rolService.crear(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<RolDto>> actualizar(@PathVariable Long id, @Valid @RequestBody UpdateRolDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Rol actualizado", false, rolService.actualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        rolService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Rol eliminado", false, null));
    }
}
