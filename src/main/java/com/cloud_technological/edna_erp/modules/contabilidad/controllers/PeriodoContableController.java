package com.cloud_technological.edna_erp.modules.contabilidad.controllers;

import com.cloud_technological.edna_erp.modules.contabilidad.dto.periodocontable.CreatePeriodoContableDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.periodocontable.PeriodoContableDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.periodocontable.PeriodoContableTableDto;
import com.cloud_technological.edna_erp.modules.contabilidad.services.PeriodoContableService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/periodos-contables")
public class PeriodoContableController {

    @Autowired private PeriodoContableService periodoContableService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<PeriodoContableTableDto>>> listar(@RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, periodoContableService.listar(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PeriodoContableDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, periodoContableService.obtenerPorId(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<PeriodoContableDto>> crear(@RequestBody CreatePeriodoContableDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Período contable creado", false, periodoContableService.crear(dto)));
    }

    @PostMapping("/cerrar/{id}")
    public ResponseEntity<ApiResponse<PeriodoContableDto>> cerrar(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Período contable cerrado", false, periodoContableService.cerrar(id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        periodoContableService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Período contable eliminado", false, null));
    }
}
