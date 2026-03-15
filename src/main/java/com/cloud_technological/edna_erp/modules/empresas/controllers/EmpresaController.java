package com.cloud_technological.edna_erp.modules.empresas.controllers;

import com.cloud_technological.edna_erp.modules.empresas.dto.empresa.CreateEmpresaDto;
import com.cloud_technological.edna_erp.modules.empresas.dto.empresa.EmpresaDto;
import com.cloud_technological.edna_erp.modules.empresas.dto.empresa.EmpresaTableDto;
import com.cloud_technological.edna_erp.modules.empresas.dto.empresa.UpdateEmpresaDto;
import com.cloud_technological.edna_erp.modules.empresas.services.EmpresaService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/empresas")
public class EmpresaController {

    @Autowired
    private EmpresaService empresaService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<EmpresaTableDto>>> listar(
            @RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, empresaService.listar(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EmpresaDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, empresaService.obtenerPorId(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<EmpresaDto>> crear(@Valid @RequestBody CreateEmpresaDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(201, "Empresa creada", false, empresaService.crear(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EmpresaDto>> actualizar(
            @PathVariable Long id, @Valid @RequestBody UpdateEmpresaDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Empresa actualizada", false,
                empresaService.actualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        empresaService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Empresa eliminada", false, null));
    }
}
