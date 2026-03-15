package com.cloud_technological.edna_erp.modules.geografia.controllers;

import com.cloud_technological.edna_erp.modules.geografia.dto.pais.CreatePaisDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.pais.PaisDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.pais.PaisTableDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.pais.UpdatePaisDto;
import com.cloud_technological.edna_erp.modules.geografia.services.PaisService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/paises")
public class PaisController {

    @Autowired
    private PaisService paisService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<PaisTableDto>>> listar(
            @RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, paisService.listar(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PaisDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, paisService.obtenerPorId(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<PaisDto>> crear(@Valid @RequestBody CreatePaisDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(201, "País creado exitosamente", false, paisService.crear(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PaisDto>> actualizar(
            @PathVariable Long id, @Valid @RequestBody UpdatePaisDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(200, "País actualizado", false, paisService.actualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        paisService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "País eliminado", false, null));
    }
}
