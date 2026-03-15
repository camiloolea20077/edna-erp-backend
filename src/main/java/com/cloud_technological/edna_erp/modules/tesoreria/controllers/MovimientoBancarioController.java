package com.cloud_technological.edna_erp.modules.tesoreria.controllers;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.movimientobancario.CreateMovimientoBancarioDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.movimientobancario.MovimientoBancarioTableDto;
import com.cloud_technological.edna_erp.modules.tesoreria.services.MovimientoBancarioService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/movimientos-bancarios")
public class MovimientoBancarioController {

    @Autowired private MovimientoBancarioService movimientoBancarioService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<MovimientoBancarioTableDto>>> listar(
            @RequestBody PageableDto<?> pageable,
            @RequestParam(required = false) Long cuentaBancariaId) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                movimientoBancarioService.listar(pageable, cuentaBancariaId)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<Void>> crear(
            @Valid @RequestBody CreateMovimientoBancarioDto dto) {
        movimientoBancarioService.crear(dto);
        return ResponseEntity.ok(new ApiResponse<>(201, "Movimiento bancario creado", false, null));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        movimientoBancarioService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Movimiento bancario eliminado", false, null));
    }
}
