package com.cloud_technological.edna_erp.modules.listas.controllers;

import com.cloud_technological.edna_erp.modules.listas.dto.lista.CreateListaDto;
import com.cloud_technological.edna_erp.modules.listas.dto.lista.ListaDto;
import com.cloud_technological.edna_erp.modules.listas.dto.lista.ListaTableDto;
import com.cloud_technological.edna_erp.modules.listas.dto.lista.UpdateListaDto;
import com.cloud_technological.edna_erp.modules.listas.services.ListaService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/listas")
public class ListaController {

    @Autowired
    private ListaService listaService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<ListaTableDto>>> listar(
            @RequestBody PageableDto<?> pageable) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, listaService.listar(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ListaDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, listaService.obtenerPorId(id)));
    }

    @GetMapping("/codigo/{codigo}")
    public ResponseEntity<ApiResponse<ListaDto>> obtenerPorCodigo(@PathVariable String codigo) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, listaService.obtenerPorCodigo(codigo)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<ListaDto>> crear(@Valid @RequestBody CreateListaDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(201, "Lista creada", false, listaService.crear(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ListaDto>> actualizar(
            @PathVariable Long id, @Valid @RequestBody UpdateListaDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Lista actualizada", false,
                listaService.actualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        listaService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Lista eliminada", false, null));
    }
}
