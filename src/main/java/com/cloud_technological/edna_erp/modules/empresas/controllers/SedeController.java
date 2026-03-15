package com.cloud_technological.edna_erp.modules.empresas.controllers;

import com.cloud_technological.edna_erp.modules.empresas.dto.sede.CreateSedeDto;
import com.cloud_technological.edna_erp.modules.empresas.dto.sede.SedeDto;
import com.cloud_technological.edna_erp.modules.empresas.dto.sede.SedeTableDto;
import com.cloud_technological.edna_erp.modules.empresas.dto.sede.UpdateSedeDto;
import com.cloud_technological.edna_erp.modules.empresas.services.SedeService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sedes")
public class SedeController {

    @Autowired
    private SedeService sedeService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<SedeTableDto>>> listar(
            @RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, sedeService.listar(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SedeDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, sedeService.obtenerPorId(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<SedeDto>> crear(@Valid @RequestBody CreateSedeDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(201, "Sede creada", false, sedeService.crear(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<SedeDto>> actualizar(
            @PathVariable Long id, @Valid @RequestBody UpdateSedeDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Sede actualizada", false,
                sedeService.actualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        sedeService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Sede eliminada", false, null));
    }
}
