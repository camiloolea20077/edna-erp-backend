package com.cloud_technological.edna_erp.modules.listas.controllers;

import com.cloud_technological.edna_erp.modules.listas.dto.lista_item.CreateListaItemDto;
import com.cloud_technological.edna_erp.modules.listas.dto.lista_item.ListaItemDto;
import com.cloud_technological.edna_erp.modules.listas.dto.lista_item.ListaItemTableDto;
import com.cloud_technological.edna_erp.modules.listas.dto.lista_item.UpdateListaItemDto;
import com.cloud_technological.edna_erp.modules.listas.services.ListaItemService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lista-items")
public class ListaItemController {

    @Autowired
    private ListaItemService listaItemService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<ListaItemTableDto>>> listar(
            @RequestBody PageableDto<?> pageable,
            @RequestParam(required = false) Long listaId) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                listaItemService.listar(pageable, listaId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ListaItemDto>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false, listaItemService.obtenerPorId(id)));
    }

    @GetMapping("/by-codigo-lista/{codigoLista}")
    public ResponseEntity<ApiResponse<List<ListaItemDto>>> listarPorCodigoLista(
            @PathVariable String codigoLista) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                listaItemService.listarPorCodigoLista(codigoLista)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<ListaItemDto>> crear(@Valid @RequestBody CreateListaItemDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(201, "Item creado", false, listaItemService.crear(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ListaItemDto>> actualizar(
            @PathVariable Long id, @Valid @RequestBody UpdateListaItemDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Item actualizado", false,
                listaItemService.actualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        listaItemService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Item eliminado", false, null));
    }
}
