package com.cloud_technological.edna_erp.modules.contabilidad.controllers;

import com.cloud_technological.edna_erp.modules.contabilidad.dto.centrocosto.CentroCostoDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.centrocosto.CentroCostoTableDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.centrocosto.CreateCentroCostoDto;
import com.cloud_technological.edna_erp.modules.contabilidad.services.CentroCostoService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/centros-costo")
public class CentroCostoController {

    @Autowired private CentroCostoService centroCostoService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<CentroCostoTableDto>>> listar(@RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, centroCostoService.listar(pageable)));
    }

    @GetMapping("/por-padre")
    public ResponseEntity<ApiResponse<List<CentroCostoTableDto>>> listarPorPadre(
            @RequestParam(required = false) Long centroPadreId) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, centroCostoService.listarPorPadre(centroPadreId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CentroCostoDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, centroCostoService.obtenerPorId(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<CentroCostoDto>> crear(@RequestBody CreateCentroCostoDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Centro de costo creado", false, centroCostoService.crear(dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        centroCostoService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Centro de costo eliminado", false, null));
    }
}
