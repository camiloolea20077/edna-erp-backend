package com.cloud_technological.edna_erp.modules.geografia.controllers;

import com.cloud_technological.edna_erp.modules.geografia.dto.departamento.CreateDepartamentoDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.departamento.DepartamentoDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.departamento.DepartamentoTableDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.departamento.UpdateDepartamentoDto;
import com.cloud_technological.edna_erp.modules.geografia.services.DepartamentoService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/departamentos")
public class DepartamentoController {

    @Autowired
    private DepartamentoService departamentoService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<DepartamentoTableDto>>> listar(
            @RequestBody PageableDto<?> pageable,
            @RequestParam(required = false) Long paisId) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                departamentoService.listar(pageable, paisId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DepartamentoDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                departamentoService.obtenerPorId(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<DepartamentoDto>> crear(@Valid @RequestBody CreateDepartamentoDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(201, "Departamento creado", false, departamentoService.crear(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DepartamentoDto>> actualizar(
            @PathVariable Long id, @Valid @RequestBody UpdateDepartamentoDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Departamento actualizado", false,
                departamentoService.actualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        departamentoService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Departamento eliminado", false, null));
    }
}
