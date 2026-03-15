package com.cloud_technological.edna_erp.modules.compras.controllers;

import com.cloud_technological.edna_erp.modules.compras.dto.ordencompra.CreateOrdenCompraDto;
import com.cloud_technological.edna_erp.modules.compras.dto.ordencompra.OrdenCompraDetalleDto;
import com.cloud_technological.edna_erp.modules.compras.dto.ordencompra.OrdenCompraDto;
import com.cloud_technological.edna_erp.modules.compras.dto.ordencompra.OrdenCompraTableDto;
import com.cloud_technological.edna_erp.modules.compras.services.OrdenCompraService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ordenes-compra")
public class OrdenCompraController {

    @Autowired private OrdenCompraService ordenCompraService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<OrdenCompraTableDto>>> listar(
            @RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                ordenCompraService.listar(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrdenCompraDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                ordenCompraService.obtenerPorId(id)));
    }

    @GetMapping("/{id}/detalle")
    public ResponseEntity<ApiResponse<List<OrdenCompraDetalleDto>>> listarDetalle(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                ordenCompraService.listarDetalle(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<OrdenCompraDto>> crear(
            @Valid @RequestBody CreateOrdenCompraDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Orden de compra creada", false,
                ordenCompraService.crear(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<OrdenCompraDto>> actualizar(
            @PathVariable Long id, @Valid @RequestBody CreateOrdenCompraDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Orden de compra actualizada", false,
                ordenCompraService.actualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        ordenCompraService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Orden de compra eliminada", false, null));
    }
}
