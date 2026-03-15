package com.cloud_technological.edna_erp.modules.contabilidad.controllers;

import com.cloud_technological.edna_erp.modules.contabilidad.dto.plancuenta.CreatePlanCuentaDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.plancuenta.PlanCuentaDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.plancuenta.PlanCuentaTableDto;
import com.cloud_technological.edna_erp.modules.contabilidad.services.PlanCuentaService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/plan-cuentas")
public class PlanCuentaController {

    @Autowired private PlanCuentaService planCuentaService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<PlanCuentaTableDto>>> listar(@RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, planCuentaService.listar(pageable)));
    }

    @GetMapping("/por-padre")
    public ResponseEntity<ApiResponse<List<PlanCuentaTableDto>>> listarPorPadre(
            @RequestParam(required = false) Long cuentaPadreId) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, planCuentaService.listarPorPadre(cuentaPadreId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PlanCuentaDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, planCuentaService.obtenerPorId(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<PlanCuentaDto>> crear(@RequestBody CreatePlanCuentaDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Cuenta creada", false, planCuentaService.crear(dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        planCuentaService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Cuenta eliminada", false, null));
    }
}
