package com.cloud_technological.edna_erp.modules.compras.controllers;

import com.cloud_technological.edna_erp.modules.compras.dto.devolucioncompra.CreateDevolucionCompraDto;
import com.cloud_technological.edna_erp.modules.compras.dto.devolucioncompra.DevolucionCompraDetalleDto;
import com.cloud_technological.edna_erp.modules.compras.dto.devolucioncompra.DevolucionCompraDto;
import com.cloud_technological.edna_erp.modules.compras.dto.devolucioncompra.DevolucionCompraTableDto;
import com.cloud_technological.edna_erp.modules.compras.services.DevolucionCompraService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/devoluciones-compra")
public class DevolucionCompraController {

    @Autowired private DevolucionCompraService devolucionCompraService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<DevolucionCompraTableDto>>> listar(
            @RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                devolucionCompraService.listar(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DevolucionCompraDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                devolucionCompraService.obtenerPorId(id)));
    }

    @GetMapping("/{id}/detalle")
    public ResponseEntity<ApiResponse<List<DevolucionCompraDetalleDto>>> listarDetalle(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                devolucionCompraService.listarDetalle(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<DevolucionCompraDto>> crear(
            @Valid @RequestBody CreateDevolucionCompraDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Devolución de compra creada", false,
                devolucionCompraService.crear(dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        devolucionCompraService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Devolución de compra eliminada", false, null));
    }
}
