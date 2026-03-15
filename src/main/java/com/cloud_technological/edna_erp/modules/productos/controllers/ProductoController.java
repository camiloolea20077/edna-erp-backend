package com.cloud_technological.edna_erp.modules.productos.controllers;

import com.cloud_technological.edna_erp.modules.productos.dto.producto.CreateProductoDto;
import com.cloud_technological.edna_erp.modules.productos.dto.producto.ProductoDto;
import com.cloud_technological.edna_erp.modules.productos.dto.producto.ProductoTableDto;
import com.cloud_technological.edna_erp.modules.productos.dto.producto.UpdateProductoDto;
import com.cloud_technological.edna_erp.modules.productos.services.ProductoService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    @Autowired private ProductoService productoService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<ProductoTableDto>>> listar(
            @RequestBody PageableDto<?> pageable,
            @RequestParam(required = false) Long categoriaId) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, productoService.listar(pageable, categoriaId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductoDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, productoService.obtenerPorId(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<ProductoDto>> crear(@Valid @RequestBody CreateProductoDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Producto creado", false, productoService.crear(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductoDto>> actualizar(
            @PathVariable Long id, @RequestBody UpdateProductoDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Producto actualizado", false, productoService.actualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Producto eliminado", false, null));
    }
}
