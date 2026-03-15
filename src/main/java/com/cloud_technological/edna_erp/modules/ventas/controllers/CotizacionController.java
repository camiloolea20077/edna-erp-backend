package com.cloud_technological.edna_erp.modules.ventas.controllers;

import com.cloud_technological.edna_erp.modules.ventas.dto.cotizacion.CotizacionDetalleDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.cotizacion.CotizacionDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.cotizacion.CotizacionTableDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.cotizacion.CreateCotizacionDto;
import com.cloud_technological.edna_erp.modules.ventas.services.CotizacionService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cotizaciones")
public class CotizacionController {

    @Autowired private CotizacionService cotizacionService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<CotizacionTableDto>>> listar(
            @RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                cotizacionService.listar(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CotizacionDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                cotizacionService.obtenerPorId(id)));
    }

    @GetMapping("/{id}/detalle")
    public ResponseEntity<ApiResponse<List<CotizacionDetalleDto>>> listarDetalle(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                cotizacionService.listarDetalle(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<CotizacionDto>> crear(
            @Valid @RequestBody CreateCotizacionDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Cotización creada", false,
                cotizacionService.crear(dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        cotizacionService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Cotización eliminada", false, null));
    }
}
