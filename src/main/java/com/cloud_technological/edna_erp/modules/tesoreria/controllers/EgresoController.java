package com.cloud_technological.edna_erp.modules.tesoreria.controllers;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.egreso.CreateEgresoDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.egreso.EgresoDetalleDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.egreso.EgresoDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.egreso.EgresoTableDto;
import com.cloud_technological.edna_erp.modules.tesoreria.services.EgresoService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/egresos")
public class EgresoController {

    @Autowired private EgresoService egresoService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<EgresoTableDto>>> listar(
            @RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                egresoService.listar(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EgresoDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                egresoService.obtenerPorId(id)));
    }

    @GetMapping("/{id}/detalle")
    public ResponseEntity<ApiResponse<List<EgresoDetalleDto>>> listarDetalle(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                egresoService.listarDetalle(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<EgresoDto>> crear(
            @Valid @RequestBody CreateEgresoDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Egreso creado", false,
                egresoService.crear(dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        egresoService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Egreso eliminado", false, null));
    }
}
