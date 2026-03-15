package com.cloud_technological.edna_erp.modules.contabilidad.controllers;

import com.cloud_technological.edna_erp.modules.contabilidad.dto.comprobante.ComprobanteDetalleDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.comprobante.ComprobanteDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.comprobante.ComprobanteTableDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.comprobante.CreateComprobanteDto;
import com.cloud_technological.edna_erp.modules.contabilidad.services.ComprobanteService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comprobantes")
public class ComprobanteController {

    @Autowired private ComprobanteService comprobanteService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<ComprobanteTableDto>>> listar(@RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, comprobanteService.listar(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ComprobanteDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, comprobanteService.obtenerPorId(id)));
    }

    @GetMapping("/{id}/detalle")
    public ResponseEntity<ApiResponse<List<ComprobanteDetalleDto>>> listarDetalle(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, comprobanteService.listarDetalle(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<ComprobanteDto>> crear(@RequestBody CreateComprobanteDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Comprobante creado", false, comprobanteService.crear(dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        comprobanteService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Comprobante eliminado", false, null));
    }
}
