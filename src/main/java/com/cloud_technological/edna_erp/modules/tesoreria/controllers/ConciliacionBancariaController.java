package com.cloud_technological.edna_erp.modules.tesoreria.controllers;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.conciliacion.ConciliacionBancariaTableDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.conciliacion.CreateConciliacionBancariaDto;
import com.cloud_technological.edna_erp.modules.tesoreria.services.ConciliacionBancariaService;
import com.cloud_technological.edna_erp.utils.ApiResponse;
import com.cloud_technological.edna_erp.utils.PageableDto;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/conciliaciones-bancarias")
public class ConciliacionBancariaController {

    @Autowired private ConciliacionBancariaService conciliacionBancariaService;

    @PostMapping("/page")
    public ResponseEntity<ApiResponse<PageImpl<ConciliacionBancariaTableDto>>> listar(
            @RequestBody PageableDto<?> pageable,
            @RequestParam(required = false) Long cuentaBancariaId) {
        return ResponseEntity.ok(new ApiResponse<>(200, "OK", false,
                conciliacionBancariaService.listar(pageable, cuentaBancariaId)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<Void>> crear(
            @Valid @RequestBody CreateConciliacionBancariaDto dto) {
        conciliacionBancariaService.crear(dto);
        return ResponseEntity.ok(new ApiResponse<>(201, "Conciliación bancaria creada", false, null));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        conciliacionBancariaService.eliminar(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Conciliación bancaria eliminada", false, null));
    }
}
