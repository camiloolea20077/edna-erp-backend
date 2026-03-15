package com.cloud_technological.edna_erp.modules.ventas.controllers;

import com.cloud_technological.edna_erp.modules.ventas.dto.facturaventa.CreateFacturaVentaDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.facturaventa.FacturaVentaDetalleDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.facturaventa.FacturaVentaDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.facturaventa.FacturaVentaTableDto;
import com.cloud_technological.edna_erp.modules.ventas.services.FacturaVentaService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/facturas")
public class FacturaVentaController {

    @Autowired private FacturaVentaService facturaVentaService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<FacturaVentaTableDto>>> listar(
            @RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                facturaVentaService.listar(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FacturaVentaDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                facturaVentaService.obtenerPorId(id)));
    }

    @GetMapping("/{id}/detalle")
    public ResponseEntity<ApiResponse<List<FacturaVentaDetalleDto>>> listarDetalle(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                facturaVentaService.listarDetalle(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<FacturaVentaDto>> crear(
            @Valid @RequestBody CreateFacturaVentaDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Factura de venta creada", false,
                facturaVentaService.crear(dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        facturaVentaService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Factura de venta eliminada", false, null));
    }
}
