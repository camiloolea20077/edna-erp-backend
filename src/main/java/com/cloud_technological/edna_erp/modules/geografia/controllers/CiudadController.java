package com.cloud_technological.edna_erp.modules.geografia.controllers;

import com.cloud_technological.edna_erp.modules.geografia.dto.ciudad.CiudadDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.ciudad.CiudadTableDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.ciudad.CreateCiudadDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.ciudad.UpdateCiudadDto;
import com.cloud_technological.edna_erp.modules.geografia.services.CiudadService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ciudades")
public class CiudadController {

    @Autowired
    private CiudadService ciudadService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<CiudadTableDto>>> listar(
            @RequestBody PageableDto<?> pageable,
            @RequestParam(required = false) Long paisId,
            @RequestParam(required = false) Long departamentoId) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                ciudadService.listar(pageable, paisId, departamentoId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CiudadDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, ciudadService.obtenerPorId(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<CiudadDto>> crear(@Valid @RequestBody CreateCiudadDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(201, "Ciudad creada", false, ciudadService.crear(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CiudadDto>> actualizar(
            @PathVariable Long id, @Valid @RequestBody UpdateCiudadDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Ciudad actualizada", false,
                ciudadService.actualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        ciudadService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Ciudad eliminada", false, null));
    }
}
