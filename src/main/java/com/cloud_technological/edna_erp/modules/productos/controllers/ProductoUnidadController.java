package com.cloud_technological.edna_erp.modules.productos.controllers;

import com.cloud_technological.edna_erp.modules.productos.dto.productounidad.CreateProductoUnidadDto;
import com.cloud_technological.edna_erp.modules.productos.dto.productounidad.ProductoUnidadDto;
import com.cloud_technological.edna_erp.modules.productos.dto.productounidad.UpdateProductoUnidadDto;
import com.cloud_technological.edna_erp.modules.productos.services.ProductoUnidadService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos/{productoId}/unidades")
public class ProductoUnidadController {

    @Autowired private ProductoUnidadService productoUnidadService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductoUnidadDto>>> listarPorProducto(@PathVariable Long productoId) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, productoUnidadService.listarPorProducto(productoId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductoUnidadDto>> obtenerPorId(
            @PathVariable Long productoId, @PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, productoUnidadService.obtenerPorId(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<ProductoUnidadDto>> crear(
            @PathVariable Long productoId, @Valid @RequestBody CreateProductoUnidadDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Unidad de producto creada", false, productoUnidadService.crear(productoId, dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductoUnidadDto>> actualizar(
            @PathVariable Long productoId, @PathVariable Long id, @RequestBody UpdateProductoUnidadDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Unidad de producto actualizada", false, productoUnidadService.actualizar(id, productoId, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(
            @PathVariable Long productoId, @PathVariable Long id) {
        productoUnidadService.eliminar(id, productoId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Unidad de producto eliminada", false, null));
    }
}
