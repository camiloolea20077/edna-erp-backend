package com.cloud_technological.edna_erp.modules.productos.controllers;

import com.cloud_technological.edna_erp.modules.productos.dto.categoria.CategoriaDto;
import com.cloud_technological.edna_erp.modules.productos.dto.categoria.CategoriaTableDto;
import com.cloud_technological.edna_erp.modules.productos.dto.categoria.CreateCategoriaDto;
import com.cloud_technological.edna_erp.modules.productos.dto.categoria.UpdateCategoriaDto;
import com.cloud_technological.edna_erp.modules.productos.services.CategoriaService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    @Autowired private CategoriaService categoriaService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<CategoriaTableDto>>> listar(
            @RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, categoriaService.listar(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoriaDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, categoriaService.obtenerPorId(id)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<CategoriaDto>> crear(@Valid @RequestBody CreateCategoriaDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(201, "Categoría creada", false, categoriaService.crear(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoriaDto>> actualizar(
            @PathVariable Long id, @RequestBody UpdateCategoriaDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Categoría actualizada", false, categoriaService.actualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        categoriaService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Categoría eliminada", false, null));
    }
}
